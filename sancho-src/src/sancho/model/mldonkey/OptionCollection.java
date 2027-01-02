package sancho.model.mldonkey;

import sancho.core.ICore;
import sancho.core.Sancho;
import sancho.model.mldonkey.enums.EnumNetwork;
import sancho.model.mldonkey.utility.MessageBuffer;
import gnu.trove.TObjectObjectProcedure;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import sancho.model.mldonkey.enums.EnumTagType;

public class OptionCollection extends ACollection_Hash {
   private static final String S_MAX_U = "max_ultrapeers";
   private static final String S_MAX_S = "max_connected_servers";

   private final RestartOptions restartOptions = new RestartOptions();
   // Why the core did not accept the last change of an option.
   private final Map<String, String> refusals = new ConcurrentHashMap<>();

   OptionCollection(ICore core) {
      super(core);
   }

   public int getMaxConnected(Network network) {
      if (network.getEnumNetwork() == EnumNetwork.SOULSEEK) {
         return 1;
      } else {
         try {
            if (!network.hasServers() && !network.hasSupernodes()) {
               return 1;
            } else {
               String prefix = network.getEnumNetwork().getDefaultOptionPrefix();
               Option option = (Option)this.get(prefix + (network.hasSupernodes() ? S_MAX_U : S_MAX_S));
               return option == null ? 1 : Integer.parseInt(option.getValue());
            }
         } catch (Exception exception) {
            return 1;
         }
      }
   }

   public void read(MessageBuffer buffer) {
      int count = buffer.getUInt16();

      for (int i = 0; i < count; i++) {
         String name = buffer.getString();
         Option option = (Option)this.get(name);
         if (option == null) {
            option = this.core.getCollectionFactory().getOption();
         }

         option.read(name, buffer);
         this.restartOptions.addValue(name, option.getValue());
         this.put(name, option);
      }

      this.setChanged();
      this.notifyObservers();
   }

   // Null if the core does not have it.
   public String getValue(String name) {
      Option option = (Option)this.get(name);
      return option == null ? null : option.getValue();
   }

   public synchronized List<Option> getOptions() {
      List<Option> options = new ArrayList<>();
      for (Object option : this.infoMap.values()) {
         options.add((Option)option);
      }

      return options;
   }

   // If the core only applies it when it starts.
   public boolean needsRestart(String name) {
      return RestartOptions.contains(name);
   }

   // If it was changed after the core started, as far as Sancho knows.
   public boolean isRestartPending(String name) {
      return this.restartOptions.isPending(name, this.getValue(name));
   }

   // The value of a pending option until the core restarts.
   public String getUsedValue(String name) {
      return this.restartOptions.getUsedValue(name);
   }

   public void addRefusal(String name, String reason) {
      this.refusals.put(name, reason);
   }

   public void forgetRefusal(String name) {
      this.refusals.remove(name);
   }

   // Null if the core did not refuse it.
   public String getRefusal(String name) {
      return this.refusals.get(name);
   }

   void setCoreUptime(int seconds) {
      this.restartOptions.setUptime(Sancho.getCoreFactory().getHostname(), seconds);
   }

   public void addSectionOption(MessageBuffer buffer) {
      String section = buffer.getString();
      String description = buffer.getString();
      String name = buffer.getString();
      Option option = (Option)this.get(name);
      if (option != null) {
         option.addSectionOption(section, description, name, buffer);
      }
   }

   public void addPluginOption(MessageBuffer buffer) {
      String section = buffer.getString();
      String description = buffer.getString();
      String name = buffer.getString();
      Option option = (Option)this.get(name);
      if (option != null) {
         option.addPluginOption(section, description, name, buffer);
      }
   }

   public String[] getAllIntOptions() {
      GetAllIntOptionsProcedure collector = new GetAllIntOptionsProcedure();
      this.forEachEntry(collector);
      return collector.getOptionList();
   }

   // Trove forEachEntry: collect the names of every option holding an integer value that can be changed.
   private static class GetAllIntOptionsProcedure implements TObjectObjectProcedure {
      ArrayList stringList = new ArrayList();

      public boolean execute(Object key, Object value) {
         String name = (String)key;
         Option option = (Option)value;
         if (option.canChange() && this.isInt(option)) {
            this.stringList.add(name);
         }

         return true;
      }

      protected boolean isInt(Option option) {
         if (option.getType() == EnumTagType.INT) {
            return true;
         } else {
            try {
               Integer.parseInt(option.getValue());
               return true;
            } catch (NumberFormatException notAnInt) {
               return false;
            }
         }
      }

      public String[] getOptionList() {
         String[] names = new String[this.stringList.size()];
         this.stringList.toArray(names);
         return names;
      }
   }
}
