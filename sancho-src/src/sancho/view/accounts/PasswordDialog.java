package sancho.view.accounts;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.model.mldonkey.AccountCollection;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;

/** Changes the password of a user. For the own one, the core also wants the current password. */
class PasswordDialog extends AccountRequestDialog {
   private final String name;
   private final boolean own;
   private Text currentText;
   private Text passwordText;
   private Text repeatedText;

   PasswordDialog(Shell shell, AccountCollection accounts, String name) {
      super(shell, accounts, format("ac.changePassword", name));
      this.name = name;
      this.own = accounts.isOwn(name);
      this.setHeader(DialogIcon.KEY, SResources.getString("ac.changePassword.heading"), format("ac.header.userOn", name, getHost()));
   }

   protected void createFields(Composite composite) {
      if (this.own) {
         this.currentText = this.createText(composite, "ac.currentPassword", "", SWT.PASSWORD);
      }

      this.passwordText = this.createText(composite, "ac.newPassword", "", SWT.PASSWORD);
      this.repeatedText = this.createText(composite, "ac.repeatPassword", "", SWT.PASSWORD);
   }

   protected String getAcceptText() {
      return SResources.getString("b.change");
   }

   // The current password can be empty: that is the default of the core for "admin".
   protected String validate() {
      return validatePasswords(this.passwordText, this.repeatedText);
   }

   protected int sendRequest() {
      return this.accounts.changePassword(this.name, this.own ? this.currentText.getText() : "", this.passwordText.getText());
   }
}
