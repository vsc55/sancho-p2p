package sancho.model.mldonkey;

import gnu.trove.TIntArrayList;
import gnu.trove.TIntObjectHashMap;
import gnu.trove.TIntObjectProcedure;
import gnu.trove.TLongIntHashMap;
import gnu.trove.TObjectProcedure;
import sancho.core.ICore;
import sancho.core.Sancho;
import sancho.model.mldonkey.enums.EnumClientType;
import sancho.model.mldonkey.utility.MessageBuffer;
import sancho.utility.ObjectMap;

public class ClientCollection extends ACollection_Int {
   private TLongIntHashMap cleanHistoryMap = new TLongIntHashMap();
   private ObjectMap friendsWeakMap = new ObjectMap(true);
   private ObjectMap pendingWeakMap = new ObjectMap(true);
   private ObjectMap uploadersWeakMap = new ObjectMap(true);
   private volatile int uploaderCount = -1;
   // The parts that the clients out of this collection have, by client and by file. The core only sends them when it
   // learns them, and a client can leave the collection and come back.
   private final TIntObjectHashMap keptAvailabilities = new TIntObjectHashMap();

   ClientCollection(ICore core) {
      super(core);
   }

   public void clean(MessageBuffer buffer) {
      int[] ids = buffer.getInt32List();
      synchronized (this) {
         this.cleanHistoryMap.put(System.currentTimeMillis(), ids.length);
      }

      CleanIntMap validClients = new CleanIntMap(new TIntArrayList(ids));
      this.retainEntries(validClients);
      this.cleanDeadClients();
      synchronized (this) {
         this.keptAvailabilities.retainEntries(validClients);
      }
   }

   public void cleanDeadClients() {
      this.retainEntries(new CleanDeadClients());
   }

   public static void removeAllFriends(ICore core) {
      core.send((short)17);
   }

   public void clientFile(MessageBuffer buffer) {
      int id = buffer.getInt32();
      Client client = this.getClient(id);
      if (client != null) {
         boolean hadFiles = client.hasFiles();
         client.readClientFile(buffer);
         if (!hadFiles) {
            this.updateWeak(client);
         }
      } else {
         Sancho.pDebug("Client " + id + " not found");
      }
   }

   public void dispose() {
      this.friendsWeakMap.deleteObservers();
      this.uploadersWeakMap.deleteObservers();
      this.forEachValue(new DisposeAll());
      super.dispose();
   }

   public Client getClient(int id) {
      return (Client)super.get(id);
   }

   public ObjectMap getFriendsWeakMap() {
      return this.friendsWeakMap;
   }

   public synchronized TLongIntHashMap getHistoryMap() {
      return this.cleanHistoryMap;
   }

   public ObjectMap getPendingWeakMap() {
      return this.pendingWeakMap;
   }

   // The map only has the ones whose details have arrived.
   public int countUploaders() {
      return this.uploaderCount < 0 ? this.uploadersWeakMap.size() : this.uploaderCount;
   }

   public ObjectMap getUploadersWeakMap() {
      return this.uploadersWeakMap;
   }

   public void pending(MessageBuffer buffer) {
      this.processMap(this.pendingWeakMap, buffer);
   }

   // Returns how many there are.
   private int processMap(ObjectMap weakMap, MessageBuffer buffer) {
      int[] ids = buffer.getInt32List();

      for (int i = 0; i < ids.length; i++) {
         this.core.send((short)36, Integer.valueOf(ids[i]));
         if (this.containsKey(ids[i])) {
            weakMap.addOrUpdate(this.get(ids[i]));
         }
      }

      TIntArrayList idList = new TIntArrayList(ids);
      Object[] keys = weakMap.getKeyArray();

      for (int i = 0; i < keys.length; i++) {
         Client client = (Client)keys[i];
         if (!idList.contains(client.getId())) {
            weakMap.remove(client);
            if (client.countObservers() == 0) {
               this.removeSource(client.getId(), client);
            }
         }
      }

      return ids.length;
   }

   public void read(MessageBuffer buffer) {
      int id = buffer.getInt32();
      Client client = (Client)this.get(id);
      if (client != null) {
         client.read(id, buffer);
      } else {
         client = this.core.getCollectionFactory().getClient();
         synchronized (this) {
            client.setAvailabilities((TIntObjectHashMap)this.keptAvailabilities.remove(id));
         }

         client.read(id, buffer);
         this.put(id, client);
      }

      this.updateWeak(client);
   }

   public void readUpdate(MessageBuffer buffer) {
      int id = buffer.getInt32();
      if (this.containsKey(id)) {
         this.getClient(id).readUpdate(buffer);
      }
   }

   public synchronized Object remove(int id) {
      Client client = (Client)super.remove(id);
      this.keepAvailabilities(client);
      return client;
   }

   private synchronized void keepAvailabilities(Client client) {
      if (client != null && client.getAvailabilities() != null) {
         this.keptAvailabilities.put(client.getId(), client.getAvailabilities());
      }
   }

   public void removeSource(int id, Client client) {
      if (!this.friendsWeakMap.containsKey(client) && !this.uploadersWeakMap.containsKey(client) && !this.pendingWeakMap.containsKey(client)) {
         this.remove(id);
      }
   }

   public void updateAvailability(MessageBuffer buffer) {
      int fileId = buffer.getInt32();
      int clientId = buffer.getInt32();
      String avail = buffer.getString(false);
      File file = (File)this.core.getFileCollection().get(fileId);
      Client client = (Client)this.get(clientId);
      if (client != null && file != null) {
         client.putAvail(fileId, avail);
      } else if (file != null) {
         synchronized (this) {
            TIntObjectHashMap availabilities = (TIntObjectHashMap)this.keptAvailabilities.get(clientId);
            if (availabilities == null) {
               availabilities = new TIntObjectHashMap();
               this.keptAvailabilities.put(clientId, availabilities);
            }

            availabilities.put(fileId, avail);
         }
      }
   }

   public void updateUploaders(ICore core) {
      synchronized (this.uploadersWeakMap) {
         Object[] keys = this.uploadersWeakMap.getKeyArray();

         for (int i = 0; i < keys.length; i++) {
            Client client = (Client)keys[i];
            core.send((short)36, Integer.valueOf(client.getId()));
         }
      }
   }

   public void updateFriends(Client client) {
      if (client.getEnumClientType() == EnumClientType.FRIEND) {
         this.friendsWeakMap.addOrUpdate(client);
      } else {
         this.friendsWeakMap.remove(client);
      }
   }

   public void updateWeak(Client client) {
      this.updateFriends(client);
      if (this.core.getProtocol() < 23) {
         if (client.isUploader() && client.isConnected()) {
            this.uploadersWeakMap.addOrUpdate(client);
         } else {
            this.uploadersWeakMap.remove(client);
         }
      }
   }

   public void uploaders(MessageBuffer buffer) {
      this.uploaderCount = this.processMap(this.uploadersWeakMap, buffer);
   }

   // Trove retainEntries filter: keep a client only while it's still observed or held by
   // one of the friends / uploaders / pending maps; drop the dead ones.
   private class CleanDeadClients implements TIntObjectProcedure {
      public boolean execute(int id, Object value) {
         Client client = (Client)value;
         boolean used = client.countObservers() != 0
            || ClientCollection.this.friendsWeakMap.containsKey(client)
            || ClientCollection.this.uploadersWeakMap.containsKey(client)
            || ClientCollection.this.pendingWeakMap.containsKey(client);
         if (!used) {
            ClientCollection.this.keepAvailabilities(client);
         }

         return used;
      }
   }

   // Trove forEachValue: drop every client's observers (on collection dispose).
   private static class DisposeAll implements TObjectProcedure {
      public boolean execute(Object value) {
         ((Client)value).deleteObservers();
         return true;
      }
   }
}
