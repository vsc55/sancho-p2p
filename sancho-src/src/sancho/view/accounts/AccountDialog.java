package sancho.view.accounts;

import java.util.Arrays;
import java.util.List;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.swt.widgets.Text;
import sancho.model.mldonkey.Account;
import sancho.model.mldonkey.AccountCollection;
import sancho.model.mldonkey.AccountGroup;
import sancho.view.utility.SResources;

/** Adds a user, or edits the data of one. The name and the password of an existing user have their own windows. */
class AccountDialog extends AccountRequestDialog {
   private final Account account;
   private Text nameText;
   private Text passwordText;
   private Text repeatedText;
   private Table groupTable;
   private Combo defaultGroupCombo;
   private Text mailText;
   private Text commitDirText;
   private Spinner maxDownloadsSpinner;

   // Without an account, the window adds a new one.
   AccountDialog(Shell shell, AccountCollection accounts, Account account) {
      super(shell, accounts, account == null ? SResources.getString("ac.addUser") : format("ac.editUser", account.getName()));
      this.account = account;
   }

   protected void createFields(Composite composite) {
      boolean adding = this.account == null;
      if (adding) {
         this.nameText = this.createText(composite, "ac.name", "", SWT.NONE);
         this.passwordText = this.createText(composite, "ac.password", "", SWT.PASSWORD);
         this.repeatedText = this.createText(composite, "ac.repeatPassword", "", SWT.PASSWORD);
      }

      this.createGroups(composite);
      this.mailText = this.createText(composite, "ac.mail", adding ? "" : this.account.getMail(), SWT.NONE);
      this.commitDirText = this.createText(composite, "ac.commitDir", adding ? "" : this.account.getCommitDir(), SWT.NONE);
      this.commitDirText.setToolTipText(SResources.getString("ac.commitDir.tooltip"));
      this.createLabel(composite, "ac.maxDownloads");
      this.maxDownloadsSpinner = new Spinner(composite, SWT.BORDER);
      this.maxDownloadsSpinner.setMaximum(Integer.MAX_VALUE);
      this.maxDownloadsSpinner.setSelection(adding ? 0 : this.account.getMaxDownloads());
      this.maxDownloadsSpinner.setEnabled(this.accounts.isManager());
      GridData gridData = new GridData();
      gridData.widthHint = this.convertWidthInCharsToPixels(10);
      this.maxDownloadsSpinner.setLayoutData(gridData);
   }

   // The core sends only the own groups to a user who is not an administrator: they can leave a group, not join one.
   private void createGroups(Composite composite) {
      Label label = this.createLabel(composite, "ac.groups");
      label.setLayoutData(new GridData(SWT.BEGINNING, SWT.BEGINNING, false, false));
      this.groupTable = new Table(composite, SWT.BORDER | SWT.CHECK | SWT.V_SCROLL);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.heightHint = this.groupTable.getItemHeight() * 5;
      this.groupTable.setLayoutData(gridData);
      List<String> ownGroups = this.account == null ? List.of() : Arrays.asList(this.account.getGroups());

      for (AccountGroup group : this.accounts.getGroups()) {
         TableItem item = new TableItem(this.groupTable, SWT.NONE);
         item.setText(group.isAdmin() ? format("ac.adminGroup", group.getName()) : group.getName());
         item.setData(group.getName());
         item.setChecked(ownGroups.contains(group.getName()));
      }

      this.createLabel(composite, "ac.defaultGroup");
      this.defaultGroupCombo = new Combo(composite, SWT.READ_ONLY);
      this.defaultGroupCombo.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      this.fillDefaultGroups(this.account == null ? "" : this.account.getDefaultGroup());
      this.groupTable.addListener(SWT.Selection, event -> {
         if (event.detail == SWT.CHECK) {
            String defaultGroup = this.getDefaultGroup();
            TableItem item = (TableItem)event.item;
            // The first group of a new user is almost always the one wanted for the downloads.
            if (this.account == null && defaultGroup.isEmpty() && item.getChecked()) {
               defaultGroup = (String)item.getData();
            }

            this.fillDefaultGroups(defaultGroup);
            this.changed();
         }
      });
   }

   // Only a group of the user can be the default one.
   private void fillDefaultGroups(String defaultGroup) {
      this.defaultGroupCombo.removeAll();
      this.defaultGroupCombo.add(SResources.getString("ac.noGroup"));
      this.defaultGroupCombo.select(0);

      for (String group : this.getCheckedGroups()) {
         this.defaultGroupCombo.add(group);
         if (group.equals(defaultGroup)) {
            this.defaultGroupCombo.select(this.defaultGroupCombo.getItemCount() - 1);
         }
      }
   }

   private String[] getCheckedGroups() {
      return Arrays.stream(this.groupTable.getItems()).filter(TableItem::getChecked).map(item -> (String)item.getData()).toArray(String[]::new);
   }

   // By position and not by text: a group could have the name shown for "none".
   private String getDefaultGroup() {
      int index = this.defaultGroupCombo.getSelectionIndex();
      return index > 0 ? this.defaultGroupCombo.getItem(index) : "";
   }

   protected String validate() {
      if (this.account != null) {
         return null;
      } else if (!AccountCollection.isValidName(this.nameText.getText())) {
         return SResources.getString("ac.error.5");
      } else if (this.accounts.getAccount(this.nameText.getText()) != null) {
         return format("ac.error.3", this.nameText.getText());
      } else {
         return validatePasswords(this.passwordText, this.repeatedText);
      }
   }

   protected int sendRequest() {
      String[] groups = this.getCheckedGroups();
      String defaultGroup = this.getDefaultGroup();
      String mail = this.mailText.getText().trim();
      String commitDir = this.commitDirText.getText().trim();
      int maxDownloads = this.maxDownloadsSpinner.getSelection();
      return this.account == null
         ? this.accounts.addAccount(this.nameText.getText(), this.passwordText.getText(), groups, defaultGroup, mail, commitDir, maxDownloads)
         : this.accounts.editAccount(this.account.getName(), groups, defaultGroup, mail, commitDir, maxDownloads);
   }
}
