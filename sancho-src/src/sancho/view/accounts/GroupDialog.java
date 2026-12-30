package sancho.view.accounts;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.model.mldonkey.AccountCollection;
import sancho.model.mldonkey.AccountGroup;
import sancho.model.mldonkey.AccountResult;
import sancho.view.utility.SResources;

/** Adds, edits, renames or deletes a group. */
class GroupDialog extends AccountRequestDialog {
   enum Action {
      ADD("ac.addGroup"),
      EDIT("ac.editGroup"),
      RENAME("ac.renameGroup"),
      DELETE("ac.deleteGroup");

      private final String titleKey;

      Action(String titleKey) {
         this.titleKey = titleKey;
      }
   }

   private final Action action;
   private final AccountGroup group;
   private Text nameText;
   private Button adminButton;

   // The group is null when adding one.
   GroupDialog(Shell shell, AccountCollection accounts, Action action, AccountGroup group) {
      super(shell, accounts, format(action.titleKey, group == null ? "" : group.getName()));
      this.action = action;
      this.group = group;
   }

   protected void createFields(Composite composite) {
      if (this.action == Action.ADD || this.action == Action.RENAME) {
         this.nameText = this.createText(composite, this.group == null ? "ac.name" : "ac.newName", this.group == null ? "" : this.group.getName(), SWT.NONE);
         this.nameText.selectAll();
      }

      if (this.action == Action.ADD || this.action == Action.EDIT) {
         this.adminButton = new Button(composite, SWT.CHECK);
         this.adminButton.setText(SResources.getString("ac.groupAdmin"));
         this.adminButton.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
         this.adminButton.setSelection(this.group != null && this.group.isAdmin());
         this.adminButton.addListener(SWT.Selection, event -> this.changed());
      }

      if (this.action == Action.DELETE) {
         this.createWideLabel(composite, format("ac.deleteGroup.question", this.group.getName()));
      }
   }

   protected String validate() {
      if (this.nameText == null) {
         return null;
      }

      String name = this.nameText.getText();
      if (!AccountCollection.isValidGroupName(name)) {
         return SResources.getString("ac.error.12");
      }

      String taken = this.accounts.findTakenGroupName(name, this.group == null ? null : this.group.getName());
      return taken != null ? format("ac.error.11", taken) : null;
   }

   protected String getMessage(AccountResult result) {
      return result.getCode() == AccountResult.GROUP_EXISTS ? format("ac.error.11", this.nameText.getText()) : super.getMessage(result);
   }

   protected int sendRequest() {
      switch (this.action) {
         case ADD:
            return this.accounts.addGroup(this.nameText.getText(), this.adminButton.getSelection());
         case EDIT:
            return this.accounts.editGroup(this.group.getName(), this.adminButton.getSelection());
         case RENAME:
            return this.accounts.renameGroup(this.group.getName(), this.nameText.getText());
         default:
            return this.accounts.deleteGroup(this.group.getName());
      }
   }
}
