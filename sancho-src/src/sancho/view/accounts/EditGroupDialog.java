package sancho.view.accounts;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntSupplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableItem;
import sancho.model.mldonkey.Account;
import sancho.model.mldonkey.AccountCollection;
import sancho.model.mldonkey.AccountGroup;
import sancho.model.mldonkey.AccountResult;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;

/**
 * Edits the members of a group, and whether they are administrators. The core keeps the groups in the data of each
 * user, so there is one request for each user that comes or goes.
 */
class EditGroupDialog extends AccountRequestDialog {
   private static final int VISIBLE_MEMBERS = 8;
   private AccountGroup group;
   private Button adminButton;
   private Table memberTable;
   // Only the users changed here, so that what somebody else changes meanwhile is respected.
   private final Map<String, Boolean> memberChanges = new HashMap<>();
   private final Deque<IntSupplier> requests = new ArrayDeque<>();
   // The user of the request that waits for its answer, or null if it is about the group.
   private String requestedMember;

   EditGroupDialog(Shell shell, AccountCollection accounts, AccountGroup group) {
      super(shell, accounts, format("ac.editGroup", group.getName()));
      this.group = group;
      this.setHeader(DialogIcon.USERS, group.getName(), describe(group));
   }

   protected String getAcceptText() {
      return SResources.getString("b.save");
   }

   protected void createFields(Composite composite) {
      this.adminButton = new Button(composite, SWT.CHECK);
      this.adminButton.setText(SResources.getString("ac.groupAdmin"));
      this.adminButton.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
      this.adminButton.setSelection(this.group.isAdmin());
      this.adminButton.setEnabled(!this.group.isBuiltIn());
      this.adminButton.addListener(SWT.Selection, event -> this.changed());
      this.createLabel(composite, "ac.members").setLayoutData(new GridData(SWT.BEGINNING, SWT.BEGINNING, false, false));
      this.memberTable = new Table(composite, SWT.BORDER | SWT.CHECK | SWT.V_SCROLL);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.heightHint = this.memberTable.getItemHeight() * VISIBLE_MEMBERS;
      this.memberTable.setLayoutData(gridData);
      this.fillMembers();
      this.memberTable.addListener(SWT.Selection, event -> {
         if (event.detail == SWT.CHECK) {
            this.memberChecked((TableItem)event.item);
         }
      });
      this.accounts.requestList();
   }

   private void memberChecked(TableItem item) {
      String name = (String)item.getData();
      this.memberChanges.put(name, item.getChecked());
      this.changed();
   }

   protected String getWarning() {
      Account own = this.accounts.getOwnAccount();
      if (own != null && this.losesPermission(own, this::willBeAdminGroupOf)) {
         return SResources.getString("ac.losePermission");
      }

      // The core moves the downloads of the group to the default one of the user.
      String names = Stream.of(this.accounts.getAccounts())
         .filter(account -> account.getDefaultGroup().equals(this.group.getName()) && this.isMemberChanged(account))
         .map(Account::getName)
         .collect(Collectors.joining(", "));
      return names.isEmpty() ? "" : format("ac.members.noDefault", names);
   }

   // For the own user, with what is chosen in the window.
   private boolean willBeAdminGroupOf(AccountGroup other) {
      Account own = this.accounts.getOwnAccount();
      if (other.getName().equals(this.group.getName())) {
         return this.adminButton.getSelection() && this.memberChanges.getOrDefault(own.getName(), this.isMember(own));
      } else {
         return other.isAdmin() && Arrays.asList(own.getGroups()).contains(other.getName());
      }
   }

   private void fillMembers() {
      Account[] all = this.accounts.getAccounts();
      Object[] shown = Stream.of(this.memberTable.getItems()).map(TableItem::getData).toArray();
      // Filling it again would move the list while it is being used.
      if (!Arrays.equals(shown, Stream.of(all).map(Account::getName).toArray())) {
         this.memberTable.removeAll();

         for (Account account : all) {
            TableItem item = new TableItem(this.memberTable, SWT.NONE);
            item.setData(account.getName());
            item.setText(this.accounts.isOwn(account.getName()) ? format("ac.you", account.getName()) : account.getName());
         }
      }

      for (int i = 0; i < all.length; i++) {
         this.memberTable.getItem(i).setChecked(this.memberChanges.getOrDefault(all[i].getName(), this.isMember(all[i])));
      }
   }

   private boolean isMember(Account account) {
      return Arrays.asList(account.getGroups()).contains(this.group.getName());
   }

   private boolean isMemberChanged(Account account) {
      return this.memberChanges.getOrDefault(account.getName(), this.isMember(account)) != this.isMember(account);
   }

   protected void accountsChanged() {
      for (AccountGroup current : this.accounts.getGroups()) {
         if (current.getName().equals(this.group.getName())) {
            if (this.adminButton.getSelection() == this.group.isAdmin()) {
               this.adminButton.setSelection(current.isAdmin());
            }

            this.group = current;
            this.setSubheading(describe(current));
         }
      }

      this.fillMembers();
   }

   protected String validate() {
      boolean unchanged = this.adminButton.getSelection() == this.group.isAdmin() && Stream.of(this.accounts.getAccounts()).noneMatch(this::isMemberChanged);
      return unchanged ? "" : null;
   }

   protected int sendRequest() {
      if (this.requests.isEmpty()) {
         this.prepareRequests();
      }

      return this.requests.remove().getAsInt();
   }

   // The own user goes last: without the group they may not be allowed to change the rest.
   private void prepareRequests() {
      boolean admin = this.adminButton.getSelection();
      Runnable changeGroup = () -> {
         if (admin != this.group.isAdmin()) {
            this.requests.add(() -> {
               this.requestedMember = null;
               return this.accounts.editGroup(this.group.getName(), admin);
            });
         }
      };
      Account own = this.accounts.getOwnAccount();
      Stream.of(this.accounts.getAccounts()).filter(account -> !this.accounts.isOwn(account.getName()) && this.isMemberChanged(account)).forEach(this::addMemberRequest);
      changeGroup.run();
      if (own != null && this.isMemberChanged(own)) {
         this.addMemberRequest(own);
      }
   }

   private void addMemberRequest(Account account) {
      boolean member = this.memberChanges.get(account.getName());
      this.requests.add(() -> this.sendMember(account, member));
   }

   // The request has all the data of the user, so it takes the latest that the core has sent.
   private int sendMember(Account account, boolean member) {
      Account current = this.accounts.getAccount(account.getName());
      Account data = current == null ? account : current;
      String groupName = this.group.getName();
      Stream<String> others = Stream.of(data.getGroups()).filter(name -> !name.equals(groupName));
      String[] groups = (member ? Stream.concat(others, Stream.of(groupName)) : others).toArray(String[]::new);
      String defaultGroup = !member && data.getDefaultGroup().equals(groupName) ? "" : data.getDefaultGroup();
      this.requestedMember = data.getName();
      return this.accounts.editAccount(data.getName(), groups, defaultGroup, data.getMail(), data.getCommitDir(), data.getMaxDownloads());
   }

   protected boolean hasMoreRequests() {
      return !this.requests.isEmpty();
   }

   // What was already done stays done. Trying again sends only what is still different.
   protected String getMessage(AccountResult result) {
      this.requests.clear();
      String message = super.getMessage(result);
      return this.requestedMember == null || message.contains(this.requestedMember) ? message : this.requestedMember + ": " + message;
   }

   protected String getDoneText() {
      return format("ac.done.76", this.group.getName());
   }
}
