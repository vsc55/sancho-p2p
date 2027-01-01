package sancho.model.mldonkey;

import sancho.core.ICore;
import sancho.model.mldonkey.utility.MessageBuffer;

public class Option45 extends Option17 {
   private Availability availability = Availability.UNKNOWN;

   public Option45(ICore core) {
      super(core);
   }

   public void addPluginOption(String plugin, String description, String name, MessageBuffer buffer) {
      super.addPluginOption(plugin, description, name, buffer);
      this.readAvailability(buffer);
   }

   public void addSectionOption(String section, String description, String name, MessageBuffer buffer) {
      super.addSectionOption(section, description, name, buffer);
      this.readAvailability(buffer);
   }

   private synchronized void readAvailability(MessageBuffer buffer) {
      this.availability = switch (buffer.getByte()) {
         case 0 -> Availability.AVAILABLE;
         case 1 -> Availability.MISSING_NETWORK;
         default -> Availability.UNAVAILABLE;
      };
   }

   public synchronized Availability getAvailability() {
      return this.availability;
   }
}
