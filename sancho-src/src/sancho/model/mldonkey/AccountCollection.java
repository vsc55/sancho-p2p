package sancho.model.mldonkey;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import sancho.core.ICore;
import sancho.core.Sancho;
import sancho.model.mldonkey.utility.MessageBuffer;
import sancho.utility.MyObservable;

/**
 * The users and groups of the core, since protocol 44. The core sends the complete list (opcode 61)
 * when it is asked for and then after each change, and one result (62) for each request (70 to 78).
 * Observers get this object for a new list, and an {@link AccountResult} for a result.
 */
public class AccountCollection extends MyObservable implements IObject {
   private static final int MIN_PROTOCOL = 44;
   private static final int MAX_NAME_BYTES = 64;
   private static final int MAX_PASSWORD_BYTES = 256;
   public static final String NO_GROUP = "none";
   private final ICore core;
   private boolean manager;
   private String ownName = "";
   private Account[] accounts = new Account[0];
   private AccountGroup[] groups = new AccountGroup[0];
   private int lastRequest;
   // Requests that change the login of this connection: {new name, new password}, null if it stays.
   private final Map<Integer, String[]> loginChanges = new HashMap<>();

   AccountCollection(ICore core) {
      this.core = core;
   }

   public static boolean isSupported(ICore core) {
      return core != null && core.getProtocol() >= MIN_PROTOCOL;
   }

   public void read(MessageBuffer buffer) {
      boolean manager = buffer.getBool();
      String ownName = buffer.getString();
      Account[] accounts = new Account[buffer.getUInt16()];
      for (int i = 0; i < accounts.length; i++) {
         accounts[i] = new Account(buffer);
      }

      AccountGroup[] groups = new AccountGroup[buffer.getUInt16()];
      for (int i = 0; i < groups.length; i++) {
         groups[i] = new AccountGroup(buffer);
      }

      Arrays.sort(accounts, Comparator.comparing(Account::getName, String.CASE_INSENSITIVE_ORDER));
      Arrays.sort(groups, Comparator.comparing(AccountGroup::getName, String.CASE_INSENSITIVE_ORDER));
      synchronized (this) {
         this.manager = manager;
         this.ownName = ownName;
         this.accounts = accounts;
         this.groups = groups;
      }

      this.setChanged();
      this.notifyObservers(this);
   }

   public void readResult(MessageBuffer buffer) {
      AccountResult result = new AccountResult(buffer);
      String[] loginChange;
      synchronized (this) {
         loginChange = this.loginChanges.remove(result.getRequest());
      }

      // Here and not in the window, which can be closed before the answer arrives.
      if (loginChange != null && result.isDone()) {
         Sancho.getCoreFactory().changeLogin(loginChange[0], loginChange[1]);
      }

      this.setChanged();
      this.notifyObservers(result);
   }

   // Whether the connected user can manage the other users and the groups.
   public synchronized boolean isManager() {
      return this.manager;
   }

   // Whether the list has arrived, so that what the connected user can do is known.
   public synchronized boolean isLoaded() {
      return !this.ownName.equals("");
   }

   // Whether the connected user can list or add shared files. The core allows both, and nothing in between, to
   // the same users that can manage the others.
   public synchronized boolean canUseShares() {
      return this.manager;
   }

   // Whether the connected user can see who is downloading from the core or waiting for it.
   public synchronized boolean canSeeUploads() {
      return this.manager;
   }

   // Whether the connected user can use the console. The core refuses many commands to the others, but not all, and
   // it sends texts about the whole core to everybody.
   public synchronized boolean canUseConsole() {
      return this.manager;
   }

   // Whether the connected user can see how the core is, which is about everybody's downloads.
   public synchronized boolean canSeeStatus() {
      return this.manager;
   }

   public synchronized boolean isOwn(String name) {
      return this.ownName.equals(name);
   }

   public synchronized Account getOwnAccount() {
      return this.getAccount(this.ownName);
   }

   public synchronized Account[] getAccounts() {
      return this.accounts;
   }

   public synchronized Account getAccount(String name) {
      for (Account account : this.accounts) {
         if (account.getName().equals(name)) {
            return account;
         }
      }

      return null;
   }

   // The user that already has a name, or null. "User" and "user" are the same: the case is only for
   // display. A user can change the case of their own name, so the one being renamed does not count.
   public synchronized String findTakenName(String name, String renamed) {
      return findTaken(Arrays.stream(this.accounts).map(Account::getName), name, renamed);
   }

   // The same for a group.
   public synchronized String findTakenGroupName(String name, String renamed) {
      return findTaken(Arrays.stream(this.groups).map(AccountGroup::getName), name, renamed);
   }

   private static String findTaken(Stream<String> names, String name, String renamed) {
      return names.filter(other -> other.equalsIgnoreCase(name) && (other.equals(name) || !other.equals(renamed))).findFirst().orElse(null);
   }

   public synchronized AccountGroup[] getGroups() {
      return this.groups;
   }

   public void requestList() {
      this.core.send((short)69);
   }

   // The requests return their number, which comes back in the AccountResult.
   public int addAccount(String name, String password, String[] groups, String defaultGroup, String mail, String commitDir, int maxDownloads) {
      return this.request(70, null, name, password, groups, defaultGroup, mail, commitDir, maxDownloads);
   }

   public int editAccount(String name, String[] groups, String defaultGroup, String mail, String commitDir, int maxDownloads) {
      return this.request(71, null, name, groups, defaultGroup, mail, commitDir, maxDownloads);
   }

   // The current password is only checked for the own user.
   public int changePassword(String name, String currentPassword, String newPassword) {
      return this.request(72, this.isOwn(name) ? new String[]{null, newPassword} : null, name, currentPassword, newPassword);
   }

   public int renameAccount(String name, String newName) {
      return this.request(73, this.isOwn(name) ? new String[]{newName, null} : null, name, newName);
   }

   // An empty new owner makes the core refuse the request if the user has downloads.
   public int deleteAccount(String name, String newOwner) {
      return this.request(74, null, name, newOwner);
   }

   public int addGroup(String name, boolean admin) {
      return this.request(75, null, name, toByte(admin));
   }

   public int editGroup(String name, boolean admin) {
      return this.request(76, null, name, toByte(admin));
   }

   public int deleteGroup(String name) {
      return this.request(77, null, name);
   }

   public int renameGroup(String name, String newName) {
      return this.request(78, null, name, newName);
   }

   private int request(int opcode, String[] loginChange, Object... fields) {
      int request;
      synchronized (this) {
         request = ++this.lastRequest;
         if (loginChange != null) {
            this.loginChanges.put(request, loginChange);
         }
      }

      Object[] args = new Object[fields.length + 1];
      args[0] = request;
      System.arraycopy(fields, 0, args, 1, fields.length);
      this.core.send((short)opcode, args);
      return request;
   }

   private static Byte toByte(boolean value) {
      return (byte)(value ? 1 : 0);
   }

   // The rules of the core for new names. A name with a colon could not log in to the web interface.
   public static boolean isValidName(String name) {
      return isValidText(name, MAX_NAME_BYTES) && name.equals(name.trim()) && name.chars().noneMatch(c -> "\"'\\:".indexOf(c) >= 0);
   }

   public static boolean isValidGroupName(String name) {
      return isValidName(name) && !isNoGroup(name);
   }

   // How the core names the group of a file that has none.
   public static boolean isNoGroup(String name) {
      return name.isEmpty() || name.equalsIgnoreCase(NO_GROUP);
   }

   public static boolean isValidPassword(String password) {
      return isValidText(password, MAX_PASSWORD_BYTES);
   }

   private static boolean isValidText(String text, int maxBytes) {
      return !text.isEmpty() && text.getBytes(StandardCharsets.UTF_8).length <= maxBytes && text.chars().noneMatch(Character::isISOControl);
   }
}
