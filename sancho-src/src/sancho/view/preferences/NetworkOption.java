package sancho.view.preferences;

import java.util.Locale;
import org.eclipse.swt.graphics.RGB;
import sancho.model.mldonkey.enums.EnumNetwork;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;

/** The options of the core that turn on a network, or a part of Donkey. */
enum NetworkOption {
   BITTORRENT(EnumNetwork.BT),
   DIRECTCONNECT(EnumNetwork.DC),
   DONKEY(EnumNetwork.DONKEY),
   FASTTRACK(EnumNetwork.FT),
   FILETP(EnumNetwork.FILETP),
   GNUTELLA(EnumNetwork.GNUT),
   GNUTELLA2(EnumNetwork.GNUT2),
   OPENNAP(EnumNetwork.OPENNP),
   SOULSEEK(EnumNetwork.SOULSEEK),
   SERVERS(DialogIcon.SERVER, "tab.servers"),
   KADEMLIA(DialogIcon.TRIANGLE_NODES, "p.network.kademlia.name"),
   OVERNET(DialogIcon.NODES, "e.network.overnet");

   private static final String PREFIX = "enable_";
   private final EnumNetwork network;
   private final DialogIcon icon;
   private final String titleKey;

   NetworkOption(EnumNetwork network) {
      this.network = network;
      this.icon = network.getIcon();
      this.titleKey = null;
   }

   // A part of Donkey: without it, it does nothing.
   NetworkOption(DialogIcon icon, String titleKey) {
      this.network = null;
      this.icon = icon;
      this.titleKey = titleKey;
   }

   static boolean isNetworkOption(String optionName) {
      return optionName.toLowerCase().startsWith(PREFIX);
   }

   // Null for a network that Sancho does not know.
   static NetworkOption find(String optionName) {
      for (NetworkOption networkOption : values()) {
         if (optionName.equalsIgnoreCase(PREFIX + networkOption.name())) {
            return networkOption;
         }
      }

      return null;
   }

   // By the name that the core gives to the network, such as "G2". Null for one that Sancho does not know.
   static NetworkOption findNetwork(String name) {
      NetworkOption networkOption = find(getOptionName(name));
      EnumNetwork enumNetwork = EnumNetwork.stringToEnum(name);
      if (networkOption == null && enumNetwork != EnumNetwork.UNKNOWN) {
         for (NetworkOption knownOption : values()) {
            if (knownOption.network == enumNetwork) {
               return knownOption;
            }
         }
      }

      return networkOption;
   }

   static String getOptionName(String networkName) {
      return PREFIX + networkName;
   }

   // For the networks that Sancho does not know too.
   static String getTitle(String optionName) {
      NetworkOption networkOption = find(optionName);
      if (networkOption == null) {
         String name = optionName.substring(PREFIX.length());
         if (name.equalsIgnoreCase("OpenFT")) {
            return "OpenFT";
         }

         return name.isEmpty() ? optionName : name.substring(0, 1).toUpperCase() + name.substring(1);
      }

      return networkOption.isPartOfDonkey() ? SResources.getString(networkOption.titleKey) : networkOption.network.getName();
   }

   boolean isPartOfDonkey() {
      return this.network == null;
   }

   // Null if it is a part of Donkey.
   EnumNetwork getNetwork() {
      return this.network;
   }

   DialogIcon getIcon() {
      return this.icon;
   }

   RGB getColor() {
      return (this.isPartOfDonkey() ? EnumNetwork.DONKEY : this.network).getColor();
   }

   String getDescription() {
      return SResources.getString("p.network." + this.name().toLowerCase(Locale.ROOT));
   }
}
