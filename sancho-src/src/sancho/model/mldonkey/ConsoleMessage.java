package sancho.model.mldonkey;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import sancho.core.Sancho;
import sancho.model.mldonkey.utility.MessageBuffer;
import sancho.utility.MyObservable;
import sancho.utility.SwissArmy;
import sancho.view.utility.SResources;

public class ConsoleMessage extends MyObservable implements IObject {
   // The core repeats the console command and answers a refusal only with an English text, which most commands
   // share. Refusals of other requests come without the command, and have opcode 60 for this.
   private static final Pattern REFUSED_COMMAND = Pattern.compile(
      "^Eval command: (\\S+)[^\\n]*\\n\\s*(You are not allowed to [^\\r\\n]*)", Pattern.MULTILINE
   );
   private static final String REFUSED_TEXT = "You are not allowed to use this command";
   private final int MAX_SIZE = 262136;
   private StringBuffer message = new StringBuffer();

   public synchronized String getMessage() {
      String text = this.message.toString();
      this.message = new StringBuffer();
      return text;
   }

   public void read(MessageBuffer buffer) {
      String chunk = SwissArmy.disableUTF8 ? buffer.getString(false) : buffer.getString();
      String notification = null;
      synchronized (this) {
         if (this.message.length() > 262136) {
            this.message.setLength(0);
         }

         this.message.append(chunk);
         if (this.countObservers() > 0) {
            notification = this.message.toString();
            this.message = new StringBuffer();
         }
      }

      if (notification != null) {
         this.setChanged();
         this.notifyObservers(notification);
      }

      this.showRefusedCommand(chunk);
   }

   // Buttons such as "Reshare directories" send console commands, and their user may never open the console.
   private void showRefusedCommand(String chunk) {
      Matcher matcher = REFUSED_COMMAND.matcher(chunk);
      if (matcher.find()) {
         String key = "refused.command." + matcher.group(1);
         String action = SResources.getString(key);
         if (action.equals(key)) {
            action = matcher.group(2).startsWith(REFUSED_TEXT) ? SResources.getString("refused.command") : null;
         }

         Sancho.showNotice(action != null ? SResources.getString("refused.noPermission").replace("{0}", action) : matcher.group(2));
      }
   }
}
