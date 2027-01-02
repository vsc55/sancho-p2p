package sancho.model.mldonkey;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import sancho.core.ICore;
import sancho.core.NoticeType;
import sancho.core.Sancho;
import sancho.model.mldonkey.enums.EnumFileState;
import sancho.model.mldonkey.utility.MessageBuffer;
import sancho.model.mldonkey.utility.RefusedRequest;
import sancho.utility.HttpsDownload;
import sancho.utility.MyObservable;
import sancho.utility.SwissArmy;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.HeaderDialog;

public class ConsoleMessage extends MyObservable implements IObject {
   // The core repeats the console command and answers a refusal only with an English text, which most commands
   // share. Refusals of other requests come without the command, and have opcode 60 for this.
   private static final Pattern REFUSED_COMMAND = Pattern.compile(
      "^Eval command: (\\S+)[^\\n]*\\n\\s*(You are not allowed to [^\\r\\n]*)", Pattern.MULTILINE
   );
   private static final String REFUSED_TEXT = "You are not allowed to use this command";
   // A new download with nobody to ask for sources: the trackers are https, or of another kind that the core can't use.
   private static final Pattern NO_TRACKERS = Pattern.compile(
      "^WARNING: download (\\d+) \\((.*)\\): (all its|none of its) trackers [^\\r\\n]*\\. (It is private|It can only|DHT is off)", Pattern.MULTILINE
   );
   // A torrent of a web site has no request to refuse: the core had already accepted the address.
   private static final Pattern DOWNLOADED_TORRENT = Pattern.compile("^WARNING: download (\\d+) \\(.*\\): (Torrent .* is already downloaded, [^\\r\\n]*)", Pattern.MULTILINE);
   // The same torrent again, before it is complete: from a web site, and sent as a file.
   private static final Pattern QUEUED_WEB_TORRENT = Pattern.compile(
      "^WARNING: download (\\d+) \\((.*)\\): A torrent with this name is already in the download queue", Pattern.MULTILINE
   );
   private static final Pattern QUEUED_TORRENT = Pattern.compile("^Error: Torrent (.*) is already in download queue", Pattern.MULTILINE);
   private static final Pattern REDIRECTED = Pattern.compile("^Failure: (http://\\S+) redirects to https: ", Pattern.MULTILINE | Pattern.CASE_INSENSITIVE);
   // The first one needs a mail server in the options of the core. The second one comes once for each download.
   private static final Pattern NOT_SAVED = Pattern.compile(
      "^(?:WARNING: .*is full, all incoming dirs are full, can not commit download (\\d+)"
         + "|Failure: could not commit download (\\d+) \\(.*\\): all incoming directories are full)", Pattern.MULTILINE
   );
   // The core repeats its last texts in each connection: this has the ones that came since Sancho started.
   private static final Set<String> SHOWN_NOTICES = Collections.synchronizedSet(new HashSet<>());
   private static final int NEW_DOWNLOAD_SECONDS = 60;
   // The core answers each command with one text.
   private static final Pattern ANSWER = Pattern.compile("^\\s*-+\\s*Eval command: ([^\\r\\n]*?)[ \\r]*\\n(.*)$", Pattern.DOTALL);
   private final int MAX_SIZE = 262136;
   private final ICore core;
   private final DiskSpace diskSpace = new DiskSpace();
   private final CoreCommands commands = new CoreCommands(this);
   private StringBuffer message = new StringBuffer();
   private final List<Question> questions = new ArrayList<>();

   private record Question(String command, Consumer<String> onAnswer) {
   }

   ConsoleMessage(ICore core) {
      this.core = core;
   }

   public CoreCommands getCommands() {
      return this.commands;
   }

   public DiskSpace getDiskSpace() {
      return this.diskSpace;
   }

   // For a command that Sancho sends on its own: its answer does not go to the console. It comes in another thread.
   public void ask(String command, Consumer<String> onAnswer) {
      synchronized (this.questions) {
         this.questions.add(new Question(command, onAnswer));
      }

      this.core.send((short)29, command);
   }

   private boolean readAnswer(String chunk) {
      Matcher matcher = ANSWER.matcher(chunk);
      if (!matcher.find()) {
         return false;
      }

      Question question;
      synchronized (this.questions) {
         // The core answers in order.
         question = this.questions.stream().filter(pending -> pending.command.equals(matcher.group(1))).findFirst().orElse(null);
         this.questions.remove(question);
      }

      if (question != null) {
         question.onAnswer.accept(matcher.group(2));
      }

      return question != null;
   }

   public synchronized String getMessage() {
      String text = this.message.toString();
      this.message = new StringBuffer();
      return text;
   }

   public void read(MessageBuffer buffer) {
      String chunk = SwissArmy.disableUTF8 ? buffer.getString(false) : buffer.getString();
      if (this.readAnswer(chunk)) {
         return;
      }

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
      this.showNoTrackers(chunk);
      this.showDownloadedTorrent(chunk);
      this.showQueuedTorrent(chunk);
      this.showNotSaved(chunk);
      if (this.diskSpace.read(chunk) && !Sancho.automated) {
         Sancho.getCoreFactory().notifyObject(this.diskSpace);
      }

      Matcher redirected = REDIRECTED.matcher(chunk);
      if (redirected.find()) {
         HttpsDownload.onRedirected(redirected.group(1));
      }
   }

   private void showNoTrackers(String chunk) {
      Matcher matcher = NO_TRACKERS.matcher(chunk);
      while (matcher.find()) {
         // The download of an old text can still be there.
         File file = this.getDownload(matcher.group(1));
         if (!SHOWN_NOTICES.add(matcher.group()) || file == null || file.getAge() > NEW_DOWNLOAD_SECONDS) {
            continue;
         }

         String reasonKey = matcher.group(3).startsWith("all") ? "sl.trackers.https" : "sl.trackers.none";
         String outcome = matcher.group(4);
         String outcomeKey = outcome.startsWith("It is") ? "sl.trackers.private" : outcome.startsWith("It can") ? "sl.trackers.onlyDHT" : "sl.trackers.noDHT";
         Sancho.showNotice(NoticeType.WARNING, HeaderDialog.format(reasonKey, matcher.group(2)) + ". " + SResources.getString(outcomeKey));
      }
   }

   private void showDownloadedTorrent(String chunk) {
      Matcher matcher = DOWNLOADED_TORRENT.matcher(chunk);
      while (matcher.find()) {
         // The core cancels this download at once, and a new connection does not get it.
         if (SHOWN_NOTICES.add(matcher.group()) && this.getDownload(matcher.group(1)) != null) {
            Sancho.showNotice(NoticeType.WARNING, RefusedRequest.translateReason(matcher.group(2)));
         }
      }
   }

   private void showQueuedTorrent(String chunk) {
      Matcher matcher = QUEUED_WEB_TORRENT.matcher(chunk);
      while (matcher.find()) {
         if (SHOWN_NOTICES.add(matcher.group()) && this.getDownload(matcher.group(1)) != null) {
            Sancho.showNotice(NoticeType.WARNING, HeaderDialog.format("refused.queuedTorrent", matcher.group(2)));
         }
      }

      // The core only sends it to who sent the torrent, and does not repeat it.
      matcher = QUEUED_TORRENT.matcher(chunk);
      while (matcher.find()) {
         Sancho.showNotice(NoticeType.WARNING, HeaderDialog.format("refused.queuedTorrent", matcher.group(1)));
      }
   }

   private void showNotSaved(String chunk) {
      Matcher matcher = NOT_SAVED.matcher(chunk);
      while (matcher.find()) {
         // An old text can be about a download that the core has saved since then.
         File file = this.getDownload(matcher.group(1) != null ? matcher.group(1) : matcher.group(2));
         if (file != null && file.getFileStateEnum() != EnumFileState.SHARED) {
            Sancho.showNotice(NoticeType.ERROR, HeaderDialog.format("sl.disk.incoming", file.getName()));
         }
      }
   }

   // The core sends a download before any text about it. Null if it is not there any more.
   private File getDownload(String id) {
      return this.core.getFileCollection().getFile(Integer.parseInt(id));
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

         Sancho.showNotice(
            NoticeType.ERROR, action != null ? SResources.getString("refused.noPermission").replace("{0}", action) : matcher.group(2)
         );
      }
   }
}
