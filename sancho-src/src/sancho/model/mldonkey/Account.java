package sancho.model.mldonkey;

import sancho.model.mldonkey.utility.MessageBuffer;

/** A user of the core, who can log in to it. Not a {@link User}, which is somebody on a P2P network. */
public class Account {
   private final String name;
   private final boolean admin;
   private final boolean builtIn;
   private final String[] groups;
   private final String defaultGroup;
   private final String mail;
   private final String commitDir;
   private final int maxDownloads;
   private final int downloads;

   Account(MessageBuffer buffer) {
      this.name = buffer.getString();
      this.admin = buffer.getBool();
      this.builtIn = buffer.getBool();
      this.groups = buffer.getStringList();
      this.defaultGroup = buffer.getString();
      this.mail = buffer.getString();
      this.commitDir = buffer.getString();
      this.maxDownloads = buffer.getInt32();
      this.downloads = buffer.getInt32();
   }

   public String getName() {
      return this.name;
   }

   public boolean isAdmin() {
      return this.admin;
   }

   public boolean isBuiltIn() {
      return this.builtIn;
   }

   public String[] getGroups() {
      return this.groups;
   }

   // Empty if the user has none.
   public String getDefaultGroup() {
      return this.defaultGroup;
   }

   public String getMail() {
      return this.mail;
   }

   public String getCommitDir() {
      return this.commitDir;
   }

   // 0 if there is no limit.
   public int getMaxDownloads() {
      return this.maxDownloads;
   }

   // -1 if the core does not tell it, as for a user who is not an administrator.
   public int getDownloads() {
      return this.downloads;
   }
}
