package sancho.view.accounts;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.core.CoreFactory;
import sancho.core.Sancho;
import sancho.model.mldonkey.Account;
import sancho.model.mldonkey.AccountCollection;
import sancho.model.mldonkey.AccountResult;
import sancho.utility.MyObservable;
import sancho.view.utility.SResources;

/**
 * The own data of a user who is not an administrator. They change their mail and password here. The groups, the folder
 * and the limit are only shown: the core would let them change some of these, but they are up to an administrator.
 */
class ProfileDialog extends AccountRequestDialog {
   private final CoreFactory coreFactory = Sancho.getCoreFactory();
   private final Account account;
   private Text mailText;

   ProfileDialog(Shell shell, AccountCollection accounts, Account account) {
      super(shell, accounts, SResources.getString("menu.tools.profile"));
      this.account = account;
   }

   protected void createFields(Composite composite) {
      this.createValue(composite, "ac.name", this.account.getName());
      this.mailText = this.createText(composite, "ac.mail", this.account.getMail(), SWT.NONE);
      this.createLabel(composite, "ac.password");
      Button passwordButton = new Button(composite, SWT.PUSH);
      passwordButton.setText(SResources.getString("ac.button.changePassword"));
      passwordButton.addListener(SWT.Selection, event -> this.changePassword());
      String none = SResources.getString("ac.noGroup");
      String groups = String.join(", ", this.account.getGroups());
      String defaultGroup = this.account.getDefaultGroup();
      this.createValue(composite, "ac.groups", groups.isEmpty() ? none : groups);
      this.createValue(composite, "ac.defaultGroup", defaultGroup.isEmpty() ? none : defaultGroup);
      String commitDir = this.account.getCommitDir();
      this.createValue(composite, "ac.commitDir", commitDir.isEmpty() ? SResources.getString("ac.usualFolder") : commitDir);
      int maxDownloads = this.account.getMaxDownloads();
      this.createValue(composite, "ac.maxDownloads.profile", maxDownloads == 0 ? SResources.getString("ac.noLimit") : String.valueOf(maxDownloads));
      this.coreFactory.addObserver(this);
   }

   private void createValue(Composite composite, String labelKey, String value) {
      this.createLabel(composite, labelKey).setLayoutData(new GridData(SWT.BEGINNING, SWT.BEGINNING, false, false));
      Label label = new Label(composite, SWT.WRAP);
      label.setText(escape(value));
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.widthHint = this.convertWidthInCharsToPixels(40);
      label.setLayoutData(gridData);
   }

   private void changePassword() {
      PasswordDialog dialog = new PasswordDialog(this.getShell(), this.accounts, this.account.getName());
      dialog.open();
      AccountResult result = dialog.getResult();
      // The connection can be lost meanwhile, which closes this window too.
      if (result != null && this.getShell() != null) {
         this.showMessage(result.getMessage());
      }
   }

   protected String validate() {
      return null;
   }

   // The request has all the values. An administrator can have changed the others since the window was opened.
   protected int sendRequest() {
      Account current = this.accounts.getOwnAccount() == null ? this.account : this.accounts.getOwnAccount();
      return this.accounts.editAccount(
         current.getName(), current.getGroups(), current.getDefaultGroup(), this.mailText.getText().trim(), current.getCommitDir(), current.getMaxDownloads()
      );
   }

   public void update(MyObservable observable, Object arg, int flags) {
      final Shell shell = this.getShell();
      if (observable != this.coreFactory) {
         super.update(observable, arg, flags);
      } else if (Boolean.FALSE.equals(arg) && shell != null && !shell.isDisposed()) {
         shell.getDisplay().asyncExec(() -> {
            if (!shell.isDisposed()) {
               this.close();
            }
         });
      }
   }

   public boolean close() {
      this.coreFactory.deleteObserver(this);
      return super.close();
   }
}
