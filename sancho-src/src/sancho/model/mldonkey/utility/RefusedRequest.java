package sancho.model.mldonkey.utility;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import sancho.core.ICore;
import sancho.core.Notice;
import sancho.core.NoticeType;
import sancho.model.mldonkey.Client;
import sancho.model.mldonkey.File;
import sancho.model.mldonkey.Network;
import sancho.model.mldonkey.Server;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.HeaderDialog;

/** A request that the core refused (opcode 60, since protocol 43). */
public class RefusedRequest {
   private static final int NO_PERMISSION = 1;
   private static final int OPTION_LOCKED = 2;
   private static final int OPTION_INVALID = 3;
   private static final String NO_HTTPS_TEXT = "https addresses are not supported";
   // The option of the port, after "of", is only there if the refused one is the switch of its network.
   private static final Pattern PORT_IN_USE = Pattern.compile(
      "Can't set (\\S+): the (\\w+) port (\\d+)(?: of (\\S+))? is already (?:in use|used by the option (\\S+))"
   );
   private static final Pattern PORT_INVALID = Pattern.compile("Can't set (\\S+): the value is not a valid port");
   private static final Pattern MISSING_NETWORK = Pattern.compile("Can't set (\\S+): this core was built without this network");
   private static final Pattern DOWNLOADED_TORRENT = Pattern.compile("Torrent (.*) is already downloaded, and this core shares it\\.?");
   private int opcode;
   private int reason;
   private int id;
   private String optionName;
   private String coreText;

   public void read(MessageBuffer buffer) {
      this.opcode = buffer.getUInt16();
      this.reason = buffer.getUInt16();
      this.id = buffer.getInt32();
      this.optionName = buffer.getString();
      this.coreText = buffer.getString();
   }

   // Sancho asks for this data on its own, so a refusal would puzzle the user:
   // QueryFormat, GetFile_locations and GetFile_info.
   public boolean isBackgroundRequest() {
      return this.opcode == 25 || this.opcode == 34 || this.opcode == 37;
   }

   // Empty if the request was not to change one option.
   public String getOptionName() {
      return this.optionName;
   }

   // A torrent that is there already has nothing wrong.
   public Notice getNotice(ICore core) {
      boolean downloaded = DOWNLOADED_TORRENT.matcher(this.coreText.trim()).matches();
      return new Notice(downloaded ? NoticeType.WARNING : NoticeType.ERROR, this.getMessage(core));
   }

   // Falls back to the text of the core (always in English) for any reason, request or item
   // that is not known here, so the core can add new ones without a new protocol version.
   public String getMessage(ICore core) {
      String message = this.getOptionMessage();
      if (message != null) {
         return message;
      }

      if (this.reason == NO_PERMISSION) {
         String action = format("refused.op." + this.opcode, this.getItemName(core));
         message = action != null ? format("refused.noPermission", action) : null;
      } else if (this.reason == OPTION_LOCKED) {
         message = format("refused.optionLocked", this.optionName);
      } else if (this.reason == OPTION_INVALID) {
         message = format("refused.optionInvalid", this.optionName);
      } else if (this.coreText.trim().startsWith(NO_HTTPS_TEXT)) {
         message = SResources.getString("refused.noHttps");
      }

      return message != null ? message : this.coreText.trim().replaceAll("\\s+", " ");
   }

   // The core has one line for each option. Null if none of them has a known reason.
   private String getOptionMessage() {
      String[] lines = this.coreText.trim().split("\\s*\n\\s*");
      String[] translated = Arrays.stream(lines).map(RefusedRequest::translateReason).toArray(String[]::new);
      return Arrays.equals(lines, translated) ? null : Arrays.stream(translated).collect(Collectors.joining(". "));
   }

   // It stays as it is if it is not a known one.
   public static String translateReason(String line) {
      Matcher downloaded = DOWNLOADED_TORRENT.matcher(line);
      if (downloaded.matches()) {
         return HeaderDialog.format("refused.downloadedTorrent", downloaded.group(1));
      }

      Matcher missing = MISSING_NETWORK.matcher(line);
      if (missing.matches()) {
         return HeaderDialog.format("refused.missingNetwork", missing.group(1));
      }

      Matcher matcher = PORT_INVALID.matcher(line);
      if (matcher.matches()) {
         return HeaderDialog.format("refused.portInvalid", matcher.group(1));
      }

      matcher = PORT_IN_USE.matcher(line);
      if (!matcher.matches()) {
         return line;
      }

      String owner = matcher.group(5);
      String key = owner == null ? "refused.portInUse" : "refused.portOfOption";
      String portOption = matcher.group(4);
      return portOption == null
         ? HeaderDialog.format(key, matcher.group(1), matcher.group(2), matcher.group(3), owner == null ? "" : owner)
         : HeaderDialog.format(key + ".network", matcher.group(1), matcher.group(2), matcher.group(3), owner == null ? "" : owner, portOption);
   }

   // Null if the text does not exist, or if it needs a name and there is none.
   private static String format(String key, String name) {
      String text = SResources.getString(key);
      if (text.equals(key)) {
         return null;
      } else if (!text.contains("{0}")) {
         return text;
      } else {
         return name != null && !name.equals("") ? text.replace("{0}", name) : null;
      }
   }

   private String getItemName(ICore core) {
      switch (this.opcode) {
         case 11:
         case 13:
         case 20:
         case 23:
         case 24:
         case 26:
         case 30:
         case 51:
         case 56:
            File file = core.getFileCollection().getFile(this.id);
            return file != null ? file.getName() : null;
         case 9:
         case 22:
         case 66:
         case 67:
            Server server = (Server)core.getServerCollection().get(this.id);
            return server != null ? server.getNameOrAddress() : null;
         case 40:
            Network network = (Network)core.getNetworkCollection().get(this.id);
            return network != null ? network.getName() : null;
         case 16:
         case 62:
            Client client = core.getClientCollection().getClient(this.id);
            return client != null ? client.getNameOrAddress() : null;
         default:
            return this.optionName;
      }
   }
}
