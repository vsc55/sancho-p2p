package sancho.model.mldonkey;

import sancho.model.mldonkey.utility.MessageBuffer;

/** A group of {@link Account}s of the core. */
public class AccountGroup {
   private final String name;
   private final boolean admin;
   private final boolean builtIn;
   private final int members;
   private final int downloads;

   AccountGroup(MessageBuffer buffer) {
      this.name = buffer.getString();
      this.admin = buffer.getBool();
      this.builtIn = buffer.getBool();
      this.members = buffer.getInt32();
      this.downloads = buffer.getInt32();
   }

   public String getName() {
      return this.name;
   }

   // Whether its members are administrators.
   public boolean isAdmin() {
      return this.admin;
   }

   public boolean isBuiltIn() {
      return this.builtIn;
   }

   // -1 if the core does not tell it, as for a user who is not an administrator.
   public int getMembers() {
      return this.members;
   }

   // -1 if the core does not tell it, as for a user who is not an administrator.
   public int getDownloads() {
      return this.downloads;
   }
}
