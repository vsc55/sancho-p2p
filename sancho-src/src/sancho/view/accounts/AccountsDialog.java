package sancho.view.accounts;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.TabFolder;
import org.eclipse.swt.widgets.TabItem;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import sancho.core.CoreFactory;
import sancho.core.Sancho;
import sancho.model.mldonkey.Account;
import sancho.model.mldonkey.AccountCollection;
import sancho.model.mldonkey.AccountGroup;
import sancho.model.mldonkey.AccountResult;
import sancho.utility.MyObservable;
import sancho.utility.MyObserver;
import sancho.utility.VersionInfo;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;

/** The users and groups of the core. Users who are not administrators only see, and can change, their own data. */
public class AccountsDialog extends Dialog implements MyObserver {
   private static final String[] USER_COLUMNS = {"ac.name", "ac.admin", "ac.groups", "ac.defaultGroup", "ac.mail", "ac.commitDir.short", "ac.maxDownloads.short", "ac.downloads"};
   private static final int[] USER_WIDTHS = {130, 95, 140, 110, 140, 110, 85, 75};
   private static final String[] GROUP_COLUMNS = {"ac.name", "ac.admin", "ac.members", "ac.downloads"};
   private static final int[] GROUP_WIDTHS = {220, 110, 90, 90};
   private final CoreFactory coreFactory = Sancho.getCoreFactory();
   private final AccountCollection accounts;
   private Table userTable;
   private Button addUserButton;
   private Button editUserButton;
   private Button passwordButton;
   private Button renameUserButton;
   private Button deleteUserButton;
   private Table groupTable;
   private Button addGroupButton;
   private Button editGroupButton;
   private Button renameGroupButton;
   private Button deleteGroupButton;
   private Label messageLabel;

   public AccountsDialog(Shell shell) {
      super(shell);
      this.setShellStyle(this.getShellStyle() | SWT.RESIZE | SWT.MAX);
      this.accounts = Sancho.getCore().getAccountCollection();
   }

   protected void configureShell(Shell shell) {
      super.configureShell(shell);
      shell.setImage(VersionInfo.getProgramIcon());
      shell.setText(SResources.getString("menu.tools.accounts"));
   }

   protected Point getInitialSize() {
      return new Point(Math.min(1080, this.getParentShell().getMonitor().getClientArea().width), 460);
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      TabFolder tabFolder = new TabFolder(composite, SWT.NONE);
      tabFolder.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
      this.createUsersTab(this.createTab(tabFolder, "ac.users", "user"));
      this.createGroupsTab(this.createTab(tabFolder, "ac.groups", "group"));
      this.messageLabel = new Label(composite, SWT.WRAP);
      this.messageLabel.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      this.accounts.addObserver(this);
      this.coreFactory.addObserver(this);
      this.refresh();
      this.accounts.requestList();
      return composite;
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString("b.close"), false);
   }

   public boolean close() {
      this.accounts.deleteObserver(this);
      this.coreFactory.deleteObserver(this);
      return super.close();
   }

   private Composite createTab(TabFolder tabFolder, String labelKey, String imageKey) {
      TabItem item = new TabItem(tabFolder, SWT.NONE);
      item.setText(SResources.getString(labelKey).replace(":", ""));
      item.setImage(SResources.getImage(imageKey));
      Composite composite = new Composite(tabFolder, SWT.NONE);
      composite.setLayout(WidgetFactory.createGridLayout(2, 5, 5, 5, 5, false));
      item.setControl(composite);
      return composite;
   }

   private void createUsersTab(Composite composite) {
      this.userTable = this.createTable(composite, USER_COLUMNS, USER_WIDTHS);
      Composite buttons = this.createButtonColumn(composite);
      this.addUserButton = this.createActionButton(buttons, "ac.button.add", () -> this.run(new AccountDialog(this.getShell(), this.accounts, null)));
      this.editUserButton = this.createActionButton(buttons, "ac.button.edit", () -> this.run(new AccountDialog(this.getShell(), this.accounts, this.getSelectedAccount())));
      this.passwordButton = this.createActionButton(
         buttons, "ac.button.password", () -> this.run(new PasswordDialog(this.getShell(), this.accounts, this.getSelectedAccount().getName()))
      );
      this.renameUserButton = this.createActionButton(
         buttons, "ac.button.rename", () -> this.run(new RenameAccountDialog(this.getShell(), this.accounts, this.getSelectedAccount().getName()))
      );
      this.deleteUserButton = this.createActionButton(
         buttons, "ac.button.delete", () -> this.run(new DeleteAccountDialog(this.getShell(), this.accounts, this.getSelectedAccount()))
      );
      this.userTable.addListener(SWT.DefaultSelection, event -> {
         if (this.getSelectedAccount() != null) {
            this.run(new AccountDialog(this.getShell(), this.accounts, this.getSelectedAccount()));
         }
      });
   }

   private void createGroupsTab(Composite composite) {
      this.groupTable = this.createTable(composite, GROUP_COLUMNS, GROUP_WIDTHS);
      Composite buttons = this.createButtonColumn(composite);
      this.addGroupButton = this.createGroupButton(buttons, "ac.button.add", GroupDialog.Action.ADD);
      this.editGroupButton = this.createGroupButton(buttons, "ac.button.edit", GroupDialog.Action.EDIT);
      this.renameGroupButton = this.createGroupButton(buttons, "ac.button.rename", GroupDialog.Action.RENAME);
      this.deleteGroupButton = this.createGroupButton(buttons, "ac.button.delete", GroupDialog.Action.DELETE);
      this.groupTable.addListener(SWT.DefaultSelection, event -> {
         if (this.editGroupButton.isEnabled() && this.accounts.isManager()) {
            this.run(new GroupDialog(this.getShell(), this.accounts, GroupDialog.Action.EDIT, this.getSelectedGroup()));
         }
      });
   }

   private Button createGroupButton(Composite buttons, String labelKey, GroupDialog.Action action) {
      return this.createActionButton(
         buttons, labelKey, () -> this.run(new GroupDialog(this.getShell(), this.accounts, action, action == GroupDialog.Action.ADD ? null : this.getSelectedGroup()))
      );
   }

   private Table createTable(Composite composite, String[] columns, int[] widths) {
      Table table = new Table(composite, SWT.BORDER | SWT.FULL_SELECTION | SWT.SINGLE);
      table.setHeaderVisible(true);
      table.setLinesVisible(true);
      table.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));

      for (int i = 0; i < columns.length; i++) {
         TableColumn column = new TableColumn(table, SWT.NONE);
         column.setText(SResources.getString(columns[i]).replace(":", ""));
         column.setWidth(widths[i]);
      }

      table.addListener(SWT.Selection, event -> this.updateButtons());
      return table;
   }

   private Composite createButtonColumn(Composite composite) {
      Composite buttons = new Composite(composite, SWT.NONE);
      buttons.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 5, false));
      buttons.setLayoutData(new GridData(SWT.FILL, SWT.BEGINNING, false, false));
      return buttons;
   }

   private Button createActionButton(Composite buttons, String labelKey, Runnable action) {
      Button button = new Button(buttons, SWT.PUSH);
      button.setText(SResources.getString(labelKey));
      button.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      button.addListener(SWT.Selection, event -> action.run());
      return button;
   }

   private void run(AccountRequestDialog dialog) {
      this.messageLabel.setText("");
      dialog.open();
      AccountResult result = dialog.getResult();
      // The connection can be lost meanwhile, which closes this window too.
      if (result != null && !this.messageLabel.isDisposed()) {
         this.messageLabel.setText(AccountRequestDialog.escape(result.getMessage()));
         this.messageLabel.setFont(result.isNotSaved() ? JFaceResources.getFontRegistry().getBold(JFaceResources.DIALOG_FONT) : null);
         this.messageLabel.getParent().layout();
      }
   }

   public void update(MyObservable observable, final Object arg, int flags) {
      final Shell shell = this.getShell();
      boolean disconnected = observable == this.coreFactory && Boolean.FALSE.equals(arg);
      if (shell != null && !shell.isDisposed() && (disconnected || arg == this.accounts)) {
         shell.getDisplay().asyncExec(new Runnable() {
            public void run() {
               if (!shell.isDisposed()) {
                  if (disconnected) {
                     AccountsDialog.this.close();
                  } else {
                     AccountsDialog.this.refresh();
                  }
               }
            }
         });
      }
   }

   private void refresh() {
      Account selectedAccount = this.getSelectedAccount();
      this.userTable.setRedraw(false);
      this.userTable.removeAll();
      for (Account account : this.accounts.getAccounts()) {
         TableItem item = new TableItem(this.userTable, SWT.NONE);
         boolean own = this.accounts.isOwn(account.getName());
         item.setData(account);
         item.setText(
            new String[]{
               own ? AccountRequestDialog.format("ac.you", account.getName()) : account.getName(),
               toText(account.isAdmin()),
               String.join(", ", account.getGroups()),
               account.getDefaultGroup(),
               account.getMail(),
               account.getCommitDir(),
               account.getMaxDownloads() == 0 ? SResources.getString("ac.noLimit") : String.valueOf(account.getMaxDownloads()),
               toText(account.getDownloads())
            }
         );
         if (selectedAccount == null ? own : account.getName().equals(selectedAccount.getName())) {
            this.userTable.setSelection(item);
         }
      }

      this.userTable.setRedraw(true);
      AccountGroup selectedGroup = this.getSelectedGroup();
      this.groupTable.setRedraw(false);
      this.groupTable.removeAll();
      for (AccountGroup group : this.accounts.getGroups()) {
         TableItem item = new TableItem(this.groupTable, SWT.NONE);
         item.setData(group);
         item.setText(new String[]{group.getName(), toText(group.isAdmin()), toText(group.getMembers()), toText(group.getDownloads())});
         if (selectedGroup != null && group.getName().equals(selectedGroup.getName())) {
            this.groupTable.setSelection(item);
         }
      }

      this.groupTable.setRedraw(true);
      this.updateButtons();
   }

   private static String toText(boolean value) {
      return SResources.getString(value ? "b.yes" : "b.no");
   }

   private static String toText(int count) {
      return count < 0 ? "-" : String.valueOf(count);
   }

   private Account getSelectedAccount() {
      TableItem[] selection = this.userTable.getSelection();
      return selection.length == 0 ? null : (Account)selection[0].getData();
   }

   private AccountGroup getSelectedGroup() {
      TableItem[] selection = this.groupTable.getSelection();
      return selection.length == 0 ? null : (AccountGroup)selection[0].getData();
   }

   private void updateButtons() {
      boolean manager = this.accounts.isManager();
      Account account = this.getSelectedAccount();
      boolean removable = account != null && !account.isBuiltIn();
      this.show(this.addUserButton, manager, true);
      this.show(this.editUserButton, true, account != null);
      this.show(this.passwordButton, true, account != null);
      this.show(this.renameUserButton, manager, removable);
      this.show(this.deleteUserButton, manager, removable && !this.accounts.isOwn(account.getName()));
      AccountGroup group = this.getSelectedGroup();
      boolean changeable = group != null && !group.isBuiltIn();
      this.show(this.addGroupButton, manager, true);
      this.show(this.editGroupButton, manager, changeable);
      this.show(this.renameGroupButton, manager, changeable);
      this.show(this.deleteGroupButton, manager, changeable);
      this.addUserButton.getParent().getParent().layout(true, true);
      this.addGroupButton.getParent().getParent().layout(true, true);
   }

   private void show(Button button, boolean visible, boolean enabled) {
      button.setVisible(visible);
      ((GridData)button.getLayoutData()).exclude = !visible;
      button.setEnabled(enabled);
   }
}
