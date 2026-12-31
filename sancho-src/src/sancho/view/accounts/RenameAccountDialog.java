package sancho.view.accounts;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.model.mldonkey.Account;
import sancho.model.mldonkey.AccountCollection;
import sancho.model.mldonkey.AccountResult;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;

/** Gives a new name to a user. */
class RenameAccountDialog extends AccountRequestDialog {
   private final String name;
   private Text nameText;

   RenameAccountDialog(Shell shell, AccountCollection accounts, Account account) {
      super(shell, accounts, format("ac.renameUser", account.getName()));
      this.name = account.getName();
      this.setHeader(null, this.name, describe(account));
   }

   protected void createFields(Composite composite) {
      this.nameText = this.createText(composite, "ac.newName", this.name, SWT.NONE);
      this.nameText.selectAll();
      Composite panel = this.createPanel(composite, DialogIcon.INFO, SResources.getString("ac.renameUser.infoTitle"));
      this.createWideLabel(panel, SResources.getString("ac.renameUser.info"));
   }

   protected String getAcceptText() {
      return SResources.getString("b.rename");
   }

   protected String validate() {
      String newName = this.nameText.getText();
      if (newName.isEmpty() || newName.equals(this.name)) {
         return "";
      } else if (!AccountCollection.isValidName(newName)) {
         return SResources.getString("ac.error.5");
      }

      String taken = this.accounts.findTakenName(newName, this.name);
      return taken != null ? format("ac.error.3", taken) : null;
   }

   protected String getMessage(AccountResult result) {
      return result.getCode() == AccountResult.USER_EXISTS ? format("ac.error.3", this.nameText.getText()) : super.getMessage(result);
   }

   protected int sendRequest() {
      return this.accounts.renameAccount(this.name, this.nameText.getText());
   }
}
