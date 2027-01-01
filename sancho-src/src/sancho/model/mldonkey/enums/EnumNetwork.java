package sancho.model.mldonkey.enums;

import java.util.List;
import java.util.Locale;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.RGB;
import sancho.view.utility.NetworkIcon;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;

public class EnumNetwork extends AbstractEnum {
   public static final EnumNetwork UNKNOWN = new EnumNetwork(0, "unknown", DialogIcon.QUESTION, new RGB(117, 117, 117));
   public static final EnumNetwork DONKEY = new EnumNetwork(1, "donkey", DialogIcon.DONKEY, new RGB(138, 94, 30));
   public static final EnumNetwork SOULSEEK = new EnumNetwork(2, "soulseek", DialogIcon.HEADPHONES, new RGB(31, 127, 179));
   public static final EnumNetwork GNUT = new EnumNetwork(4, "gnutella", DialogIcon.NODES, new RGB(107, 91, 210));
   public static final EnumNetwork GNUT2 = new EnumNetwork(8, "gnutella2", DialogIcon.TRIANGLE_NODES, new RGB(142, 68, 173));
   public static final EnumNetwork OV = new EnumNetwork(16, "overnet", DialogIcon.NODES, new RGB(138, 94, 30));
   public static final EnumNetwork BT = new EnumNetwork(32, "bittorrent", DialogIcon.TORRENT, new RGB(214, 96, 0));
   public static final EnumNetwork FT = new EnumNetwork(64, "fasttrack", DialogIcon.LIGHTNING, new RGB(27, 95, 193));
   public static final EnumNetwork OPENNP = new EnumNetwork(128, "opennap", DialogIcon.MUSIC, new RGB(84, 110, 122));
   public static final EnumNetwork DC = new EnumNetwork(256, "directconnect", DialogIcon.DIRECT_CONNECT, new RGB(30, 132, 63));
   public static final EnumNetwork MULTINET = new EnumNetwork(512, "multinet", DialogIcon.GLOBE, new RGB(160, 59, 59));
   public static final EnumNetwork FILETP = new EnumNetwork(1024, "filetp", DialogIcon.FILE_DOWNLOAD, new RGB(0, 131, 143));
   public static final List<EnumNetwork> ALL = List.of(UNKNOWN, DONKEY, SOULSEEK, GNUT, GNUT2, OV, BT, FT, OPENNP, DC, MULTINET, FILETP);
   private final String resName;
   private final DialogIcon icon;
   private final RGB color;

   private EnumNetwork(int value, String name, DialogIcon icon, RGB color) {
      super(value, "e.network." + name);
      this.resName = "e.network." + name;
      this.icon = icon;
      this.color = color;
   }

   public DialogIcon getIcon() {
      return this.icon;
   }

   public RGB getColor() {
      return this.color;
   }

   public Image getImage() {
      return this.getImage(NetworkIcon.State.CONNECTED);
   }

   public Image getImage(NetworkIcon.State state) {
      return SResources.getImage(this.getImageString(state));
   }

   public ImageDescriptor getImageDescriptor() {
      return SResources.getImageDescriptor(this.getImageString());
   }

   public String getImageString() {
      return this.getImageString(NetworkIcon.State.CONNECTED);
   }

   public String getImageString(NetworkIcon.State state) {
      return this.resName + "." + state.name().toLowerCase(Locale.ROOT);
   }

   public static EnumNetwork stringToEnum(String name) {
      if (name.equalsIgnoreCase("Donkey")) {
         return DONKEY;
      } else if (name.equalsIgnoreCase("Fasttrack")) {
         return FT;
      } else if (name.equalsIgnoreCase("Soulseek")) {
         return SOULSEEK;
      } else if (name.equalsIgnoreCase("BitTorrent")) {
         return BT;
      } else if (name.equalsIgnoreCase("Overnet")) {
         return OV;
      } else if (name.equalsIgnoreCase("Gnutella")) {
         return GNUT;
      } else if (name.equalsIgnoreCase("Gnutella2") || name.equalsIgnoreCase("G2")) {
         return GNUT2;
      } else if (name.equalsIgnoreCase("Direct Connect")) {
         return DC;
      } else if (name.equalsIgnoreCase("Open Napster") || name.equalsIgnoreCase("OpenNapster")) {
         return OPENNP;
      } else if (name.equalsIgnoreCase("MultiNet")) {
         return MULTINET;
      } else {
         return name.equalsIgnoreCase("FileTP") ? FILETP : UNKNOWN;
      }
   }

   public String getTempFilePrefix() {
      if (this == BT) {
         return "BT-";
      } else if (this == FT) {
         return "FT-";
      } else if (this == SOULSEEK) {
         return "SK-";
      } else if (this == DC) {
         return "DC-";
      } else if (this == GNUT) {
         return "GNUT-";
      } else if (this == GNUT2) {
         return "GNUT-";
      } else {
         return this == OPENNP ? "ON-" : "";
      }
   }

   public String getDefaultOptionPrefix() {
      if (this == BT) {
         return "BT-";
      } else if (this == FT) {
         return "FT-";
      } else if (this == SOULSEEK) {
         return "SLSK-";
      } else if (this == DC) {
         return "DC-";
      } else if (this == GNUT) {
         return "GNUT-";
      } else if (this == GNUT2) {
         return "G2-";
      } else if (this == OPENNP) {
         return "OpenNap-";
      } else if (this == FILETP) {
         return "FTP-";
      } else {
         return this == DONKEY ? "ED2K-" : "";
      }
   }
}
