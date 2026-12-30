package sancho.view.accounts;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import sancho.model.mldonkey.Account;
import sancho.model.mldonkey.AccountCollection;
import sancho.view.utility.SResources;

/** Deletes a user, and gives their downloads to another one. */
class DeleteAccountDialog extends AccountRequestDialog {
   private final Account account;
   private Combo ownerCombo;

   DeleteAccountDialog(Shell shell, AccountCollection accounts, Account account) {
      super(shell, accounts, format("ac.deleteUser", account.getName()));
      this.account = account;
   }

   protected void createFields(Composite composite) {
      int downloads = Math.max(0, this.account.getDownloads());
      String question = format(downloads == 0 ? "ac.deleteUser.noDownloads" : "ac.deleteUser.question", this.account.getName());
      this.createWideLabel(composite, question.replace("{1}", String.valueOf(downloads)));
      this.createLabel(composite, "ac.newOwner");
      this.ownerCombo = new Combo(composite, SWT.READ_ONLY);
      this.ownerCombo.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      this.ownerCombo.add(SResources.getString("ac.newOwner.none"));

      for (Account other : this.accounts.getAccounts()) {
         if (!other.getName().equals(this.account.getName())) {
            this.ownerCombo.add(other.getName());
         }
      }

      // The number of downloads can have grown since the core sent the list, so the choice is always there.
      this.ownerCombo.select(0);
      this.ownerCombo.addListener(SWT.Selection, event -> this.changed());
   }

   private String getNewOwner() {
      int index = this.ownerCombo.getSelectionIndex();
      return index > 0 ? this.ownerCombo.getItem(index) : "";
   }

   protected String validate() {
      return this.account.getDownloads() > 0 && this.getNewOwner().isEmpty() ? format("ac.error.9", this.account.getName()) : null;
   }

   protected int sendRequest() {
      return this.accounts.deleteAccount(this.account.getName(), this.getNewOwner());
   }
}
