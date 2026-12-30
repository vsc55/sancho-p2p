package sancho.view.accounts;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import sancho.model.mldonkey.Account;
import sancho.model.mldonkey.AccountCollection;
import sancho.model.mldonkey.File;
import sancho.model.mldonkey.File41;
import sancho.utility.VersionInfo;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;

/**
 * Changes the owner and the group of downloads, chosen from the users and groups of the core. It only
 * offers what the core accepts: only an administrator can change the owner, and the group has to be
 * one of the groups of the owner.
 */
public class FileOwnerDialog extends Dialog {
   private static final int MIN_WIDTH_IN_CHARS = 40;
   private final AccountCollection accounts;
   private final List<File> files;
   // The names in the same order as in the lists. Null is "do not change", for files with different values.
   private final List<String> owners = new ArrayList<>();
   private final List<String> groups = new ArrayList<>();
   private Combo ownerCombo;
   private Combo groupCombo;

   public FileOwnerDialog(Shell shell, AccountCollection accounts, List<File> files) {
      super(shell);
      this.accounts = accounts;
      this.files = files;
   }

   // The core only lets an administrator or the owner change something.
   public static boolean canChange(AccountCollection accounts, List<File> files) {
      return accounts.isManager() || files.stream().allMatch(file -> accounts.getAccount(file.getUser()) != null && accounts.isOwn(file.getUser()));
   }

   protected void configureShell(Shell shell) {
      super.configureShell(shell);
      shell.setImage(VersionInfo.getProgramIcon());
      shell.setText(SResources.getString("ac.fileOwner"));
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      composite.setLayout(WidgetFactory.createGridLayout(2, 10, 10, 10, 6, false));
      Label label = new Label(composite, SWT.WRAP);
      label.setText(this.files.size() == 1
         ? AccountRequestDialog.escape(this.files.get(0).getName())
         : AccountRequestDialog.format("ac.fileOwner.count", String.valueOf(this.files.size())));
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1);
      gridData.widthHint = this.convertWidthInCharsToPixels(60);
      label.setLayoutData(gridData);
      this.ownerCombo = this.createCombo(composite, "ac.fileOwner.owner");
      this.groupCombo = this.createCombo(composite, "dd.f.group");
      this.fillOwners();
      this.fillGroups();
      this.ownerCombo.setEnabled(this.accounts.isManager());
      this.ownerCombo.addListener(SWT.Selection, event -> this.fillGroups());
      return composite;
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.OK_ID, SResources.getString("b.ok"), true);
      this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString("b.cancel"), false);
   }

   private Combo createCombo(Composite composite, String labelKey) {
      Label label = new Label(composite, SWT.NONE);
      label.setText(SResources.getString(labelKey));
      Combo combo = new Combo(composite, SWT.READ_ONLY);
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.widthHint = this.convertWidthInCharsToPixels(MIN_WIDTH_IN_CHARS);
      combo.setLayoutData(gridData);
      return combo;
   }

   private void fillOwners() {
      String owner = this.getCommon(File::getUser);
      // Also when the list does not have the owner, so that nothing changes without choosing it.
      if (owner == null || this.accounts.getAccount(owner) == null || !File41.isCommandArgument(owner)) {
         this.add(this.ownerCombo, this.owners, null, SResources.getString("ac.fileOwner.unchanged"));
      }

      for (Account account : this.accounts.getAccounts()) {
         if (File41.isCommandArgument(account.getName())) {
            this.add(this.ownerCombo, this.owners, account.getName(), account.getName());
         }
      }

      this.ownerCombo.select(Math.max(0, this.owners.indexOf(owner)));
   }

   private void fillGroups() {
      String owner = this.getSelected(this.ownerCombo, this.owners);
      String group = this.getCommon(file -> this.getGroupAfter(file, owner));
      List<String> allowed = this.getAllowedGroups(owner);
      this.groupCombo.removeAll();
      this.groups.clear();
      if (group == null || !group.isEmpty() && !allowed.contains(group)) {
         this.add(this.groupCombo, this.groups, null, SResources.getString("ac.fileOwner.unchanged"));
      }

      this.add(this.groupCombo, this.groups, "", SResources.getString("ac.noGroup"));
      for (String name : allowed) {
         this.add(this.groupCombo, this.groups, name, name);
      }

      this.groupCombo.select(Math.max(0, this.groups.indexOf(group)));
   }

   private void add(Combo combo, List<String> names, String name, String text) {
      combo.add(text);
      names.add(name);
   }

   private String getSelected(Combo combo, List<String> names) {
      return names.get(combo.getSelectionIndex());
   }

   // The value that all the files have, or null.
   private String getCommon(Function<File, String> getter) {
      String value = getter.apply(this.files.get(0));
      return this.files.stream().allMatch(file -> getter.apply(file).equals(value)) ? value : null;
   }

   // The groups of the new owner or, if it does not change, the ones that the owners of all the files have.
   private List<String> getAllowedGroups(String owner) {
      List<String> allowed = null;

      for (File file : this.files) {
         Account account = this.accounts.getAccount(owner == null ? file.getUser() : owner);
         List<String> accountGroups = account == null ? List.of() : Arrays.asList(account.getGroups());
         if (allowed == null) {
            allowed = new ArrayList<>(accountGroups);
         } else {
            allowed.retainAll(accountGroups);
         }
      }

      allowed.removeIf(name -> !File41.isCommandArgument(name));
      return allowed;
   }

   private static String getGroup(File file) {
      return AccountCollection.isNoGroup(file.getGroup()) ? "" : file.getGroup();
   }

   // The core keeps the group if the new owner is in it, and otherwise changes it to the default one.
   private String getGroupAfter(File file, String owner) {
      String group = getGroup(file);
      Account account = owner == null || owner.equals(file.getUser()) ? null : this.accounts.getAccount(owner);
      return account == null || group.isEmpty() || Arrays.asList(account.getGroups()).contains(group) ? group : account.getDefaultGroup();
   }

   protected void okPressed() {
      String owner = this.getSelected(this.ownerCombo, this.owners);
      String group = this.getSelected(this.groupCombo, this.groups);

      for (File file : this.files) {
         boolean groupChanges = group != null && !group.equals(this.getGroupAfter(file, owner));
         if (owner != null && !owner.equals(file.getUser())) {
            file.chown(owner);
         }

         if (groupChanges) {
            file.chgrp(group.isEmpty() ? AccountCollection.NO_GROUP : group);
         }
      }

      super.okPressed();
   }
}
