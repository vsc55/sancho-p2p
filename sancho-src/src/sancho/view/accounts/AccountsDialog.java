package sancho.view.accounts;

import java.util.Set;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import sancho.core.CoreFactory;
import sancho.core.NoticeType;
import sancho.core.Sancho;
import sancho.model.mldonkey.Account;
import sancho.model.mldonkey.AccountCollection;
import sancho.model.mldonkey.AccountGroup;
import sancho.utility.MyObservable;
import sancho.utility.MyObserver;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.dialogs.UnderlineTabRenderer;

/** The users and groups of the core, for administrators. The other users have ProfileDialog. */
public class AccountsDialog extends HeaderDialog implements MyObserver {
   private static final String[] USER_COLUMNS = {"ac.name", "ac.admin", "ac.groups", "ac.defaultGroup", "ac.mail", "ac.commitDir.short", "ac.maxDownloads.short", "ac.downloads"};
   private static final int[] USER_WIDTHS = {130, 95, 140, 110, 140, 110, 85, 75};
   private static final String[] GROUP_COLUMNS = {"ac.name", "ac.admin", "ac.members", "ac.downloads"};
   private static final Set<String> NUMBER_COLUMNS = Set.of("ac.members", "ac.downloads");
   private static final int[] GROUP_WIDTHS = {220, 110, 90, 90};
   private final CoreFactory coreFactory = Sancho.getCoreFactory();
   private final AccountCollection accounts;
   private CTabItem userTab;
   private CTabItem groupTab;
   private Table userTable;
   private Button editUserButton;
   private Button passwordButton;
   private Button renameUserButton;
   private Button deleteUserButton;
   private Table groupTable;
   private Button editGroupButton;
   private Button renameGroupButton;
   private Button deleteGroupButton;
   private Label messageLabel;

   public AccountsDialog(Shell shell) {
      super(shell, SResources.getString("menu.tools.accounts"));
      this.setHeader(DialogIcon.USERS, SResources.getString("menu.tools.accounts"), format("ac.header.accounts", Sancho.getCoreFactory().getHostname()));
      this.setShellStyle(this.getShellStyle() | SWT.RESIZE | SWT.MAX);
      this.accounts = Sancho.getCore().getAccountCollection();
   }

   // The window for what the connected user can do: manage the users and groups, or only change their own data.
   public static void openFor(Shell shell, AccountCollection accounts) {
      if (accounts.isManager()) {
         new AccountsDialog(shell).open();
      } else if (accounts.getOwnAccount() != null) {
         ProfileDialog dialog = new ProfileDialog(shell, accounts, accounts.getOwnAccount());
         dialog.open();
         if (dialog.getResult() != null) {
            Sancho.showNotice(NoticeType.INFO, dialog.getDoneMessage());
         }
      }
   }

   protected Point getInitialSize() {
      return new Point(Math.min(1080, this.getParentShell().getMonitor().getClientArea().width), 460);
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      composite.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 0, false));
      CTabFolder tabFolder = UnderlineTabRenderer.createTabFolder(composite);
      this.userTab = new CTabItem(tabFolder, SWT.NONE);
      UnderlineTabRenderer.setIcon(this.userTab, DialogIcon.USER);
      this.createUsersTab(this.createPage(this.userTab));
      this.groupTab = new CTabItem(tabFolder, SWT.NONE);
      UnderlineTabRenderer.setIcon(this.groupTab, DialogIcon.USERS);
      this.createGroupsTab(this.createPage(this.groupTab));
      this.accounts.addObserver(this);
      this.coreFactory.addObserver(this);
      this.refresh();
      tabFolder.setSelection(this.userTab);
      this.accounts.requestList();
      return composite;
   }

   protected void createButtonBarStart(Composite row) {
      this.messageLabel = new Label(row, SWT.WRAP);
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.horizontalIndent = MARGIN;
      this.messageLabel.setLayoutData(gridData);
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString("b.close"), false);
   }

   public boolean close() {
      this.accounts.deleteObserver(this);
      this.coreFactory.deleteObserver(this);
      return super.close();
   }

   private Composite createPage(CTabItem tab) {
      Composite composite = new Composite(tab.getParent(), SWT.NONE);
      composite.setLayout(WidgetFactory.createGridLayout(2, MARGIN, MARGIN, 8, 0, false));
      tab.setControl(composite);
      return composite;
   }

   private void createUsersTab(Composite composite) {
      this.userTable = this.createTable(composite, USER_COLUMNS, USER_WIDTHS);
      Composite buttons = this.createButtonColumn(composite);
      this.createActionButton(buttons, "ac.button.add", () -> this.run(new AccountDialog(this.getShell(), this.accounts, null)));
      this.editUserButton = this.createActionButton(buttons, "ac.button.edit", () -> this.run(new AccountDialog(this.getShell(), this.accounts, this.getSelectedAccount())));
      this.passwordButton = this.createActionButton(
         buttons, "ac.button.password", () -> this.run(new PasswordDialog(this.getShell(), this.accounts, this.getSelectedAccount().getName()))
      );
      this.renameUserButton = this.createActionButton(
         buttons, "ac.button.rename", () -> this.run(new RenameAccountDialog(this.getShell(), this.accounts, this.getSelectedAccount()))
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
      this.createGroupButton(buttons, "ac.button.add", GroupDialog.Action.ADD);
      this.editGroupButton = this.createActionButton(
         buttons, "ac.button.edit", () -> this.run(new EditGroupDialog(this.getShell(), this.accounts, this.getSelectedGroup()))
      );
      this.renameGroupButton = this.createGroupButton(buttons, "ac.button.rename", GroupDialog.Action.RENAME);
      this.deleteGroupButton = this.createGroupButton(buttons, "ac.button.delete", GroupDialog.Action.DELETE);
      this.groupTable.addListener(SWT.DefaultSelection, event -> {
         if (this.getSelectedGroup() != null) {
            this.run(new EditGroupDialog(this.getShell(), this.accounts, this.getSelectedGroup()));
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
         TableColumn column = new TableColumn(table, NUMBER_COLUMNS.contains(columns[i]) ? SWT.RIGHT : SWT.LEFT);
         column.setText(getLabelText(columns[i]));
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
      // The connection can be lost meanwhile, which closes this window too.
      if (dialog.getResult() != null && !this.messageLabel.isDisposed()) {
         this.messageLabel.setText(escape(dialog.getDoneMessage()));
         this.messageLabel.setFont(dialog.isNotSaved() ? JFaceResources.getFontRegistry().getBold(JFaceResources.DIALOG_FONT) : null);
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
                  // An administrator can lose the permission meanwhile.
                  if (disconnected || !AccountsDialog.this.accounts.isManager()) {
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
               own ? format("ac.you", account.getName()) : account.getName(),
               toText(account.isAdmin()),
               String.join(", ", account.getGroups()),
               account.getDefaultGroup(),
               account.getMail(),
               account.getCommitDir(),
               account.getMaxDownloads() == 0 ? SResources.getString("ac.noLimit") : String.valueOf(account.getMaxDownloads()),
               AccountRequestDialog.toText(account.getDownloads())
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
         item.setText(new String[]{group.getName(), toText(group.isAdmin()), AccountRequestDialog.toText(group.getMembers()), AccountRequestDialog.toText(group.getDownloads())});
         if (selectedGroup != null && group.getName().equals(selectedGroup.getName())) {
            this.groupTable.setSelection(item);
         }
      }

      this.groupTable.setRedraw(true);
      this.userTab.setText(getTabText("ac.users", this.userTable));
      this.groupTab.setText(getTabText("ac.groups", this.groupTable));
      this.updateButtons();
   }

   private static String getTabText(String labelKey, Table table) {
      return getLabelText(labelKey) + " (" + table.getItemCount() + ")";
   }

   private static String toText(boolean value) {
      return SResources.getString(value ? "b.yes" : "b.no");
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
      Account account = this.getSelectedAccount();
      boolean removable = account != null && !account.isBuiltIn();
      this.editUserButton.setEnabled(account != null);
      this.passwordButton.setEnabled(account != null);
      this.renameUserButton.setEnabled(removable);
      this.deleteUserButton.setEnabled(removable && !this.accounts.isOwn(account.getName()));
      AccountGroup group = this.getSelectedGroup();
      boolean changeable = group != null && !group.isBuiltIn();
      // The members of a built-in group can be changed.
      this.editGroupButton.setEnabled(group != null);
      this.renameGroupButton.setEnabled(changeable);
      this.deleteGroupButton.setEnabled(changeable);
   }
}
