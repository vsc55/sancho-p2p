package sancho.view.accounts;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.core.CoreFactory;
import sancho.core.Sancho;
import sancho.model.mldonkey.Account;
import sancho.model.mldonkey.AccountCollection;
import sancho.model.mldonkey.AccountResult;
import sancho.utility.MyObservable;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;

/**
 * The own data of a user who is not an administrator. They change their mail and password here. The groups, the folder
 * and the limit are only shown, because only an administrator can change them.
 */
class ProfileDialog extends AccountRequestDialog {
   private final CoreFactory coreFactory = Sancho.getCoreFactory();
   private final Account account;
   private Text mailText;

   ProfileDialog(Shell shell, AccountCollection accounts, Account account) {
      super(shell, accounts, SResources.getString("menu.tools.profile"));
      this.account = account;
      this.setHeader(null, account.getName(), format("ac.profile.host", getHost()));
   }

   protected void createFields(Composite composite) {
      this.mailText = this.createText(composite, "ac.mail", this.account.getMail(), SWT.NONE);
      this.mailText.setMessage(SResources.getString("ac.noMail"));
      this.createLabel(composite, "ac.password");
      Button passwordButton = new Button(composite, SWT.PUSH);
      passwordButton.setText(SResources.getString("ac.button.changePassword"));
      passwordButton.addListener(SWT.Selection, event -> this.changePassword());
      this.createAdministratorPanel(composite);
      this.coreFactory.addObserver(this);
   }

   private void createAdministratorPanel(Composite parent) {
      Composite panel = this.createPanel(parent, DialogIcon.LOCK, SResources.getString("ac.profile.administrator"));
      String none = SResources.getString("ac.noGroup");
      String groups = String.join(", ", this.account.getGroups());
      String defaultGroup = this.account.getDefaultGroup();
      String commitDir = this.account.getCommitDir();
      int maxDownloads = this.account.getMaxDownloads();
      this.createPanelValue(panel, "ac.groups", groups.isEmpty() ? none : groups);
      this.createPanelValue(panel, "ac.defaultGroup", defaultGroup.isEmpty() ? none : defaultGroup);
      this.createPanelValue(panel, "ac.commitDir", commitDir.isEmpty() ? SResources.getString("ac.usualFolder") : commitDir);
      this.createPanelValue(panel, "ac.maxDownloads", maxDownloads == 0 ? SResources.getString("ac.noLimit") : String.valueOf(maxDownloads));
   }

   protected String getAcceptText() {
      return SResources.getString("b.save");
   }

   private void changePassword() {
      PasswordDialog dialog = new PasswordDialog(this.getShell(), this.accounts, this.account.getName());
      dialog.open();
      AccountResult result = dialog.getResult();
      // The connection can be lost meanwhile, which closes this window too.
      if (result != null && this.getShell() != null) {
         this.showMessage(dialog.getDoneMessage());
      }
   }

   // Nothing to save is not a problem to explain, so it has no text.
   protected String validate() {
      return this.mailText.getText().trim().equals(this.account.getMail()) ? "" : null;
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
