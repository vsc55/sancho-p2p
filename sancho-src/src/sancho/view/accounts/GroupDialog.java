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
import sancho.view.utility.dialogs.DialogIcon;

/** Adds, edits, renames or deletes a group. */
class GroupDialog extends AccountRequestDialog {
   enum Action {
      ADD("ac.addGroup", "b.add"),
      EDIT("ac.editGroup", "b.save"),
      RENAME("ac.renameGroup", "b.rename"),
      DELETE("ac.deleteGroup", "b.delete");

      private final String titleKey;
      private final String acceptKey;

      Action(String titleKey, String acceptKey) {
         this.titleKey = titleKey;
         this.acceptKey = acceptKey;
      }
   }

   private final Action action;
   private AccountGroup group;
   private Text nameText;
   private Button adminButton;

   // The group is null when adding one.
   GroupDialog(Shell shell, AccountCollection accounts, Action action, AccountGroup group) {
      super(shell, accounts, format(action.titleKey, group == null ? "" : group.getName()));
      this.action = action;
      this.group = group;
      if (action == Action.ADD) {
         this.setHeader(DialogIcon.USERS, SResources.getString("ac.addGroup"), format("ac.header.on", getHost()));
      } else if (action == Action.DELETE) {
         this.setTone(Tone.DANGER);
         this.setHeader(DialogIcon.DELETE, format("ac.deleteGroup.question", group.getName()), describe(group));
      } else {
         this.setHeader(DialogIcon.USERS, group.getName(), describe(group));
      }
   }

   protected String getAcceptText() {
      return SResources.getString(this.action.acceptKey);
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
         this.createWideLabel(composite, SResources.getString("ac.deleteGroup.info"));
         this.accounts.requestList();
      }
   }

   // Members or downloads can have come or gone since the core sent the list.
   protected void accountsChanged() {
      for (AccountGroup current : this.accounts.getGroups()) {
         if (this.group != null && current.getName().equals(this.group.getName())) {
            this.group = current;
            this.setSubheading(describe(current));
         }
      }
   }

   protected String validate() {
      if (this.action == Action.DELETE) {
         return this.group.getMembers() > 0 || this.group.getDownloads() > 0 ? "" : null;
      } else if (this.action == Action.EDIT) {
         return this.adminButton.getSelection() == this.group.isAdmin() ? "" : null;
      }

      String name = this.nameText.getText();
      if (name.isEmpty() || this.group != null && name.equals(this.group.getName())) {
         return "";
      } else if (!AccountCollection.isValidGroupName(name)) {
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
