package sancho.model.mldonkey;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What the core only says with console commands, with texts for people: when it started, its disks and its ports. They are
 * the same in all the versions since 3.0.0. What is not understood is left out.
 */
public class CoreInfo {
   public static final int UNKNOWN = -1;
   private static final Pattern UPTIME = Pattern.compile("uptime: (?:(\\d+)d )?(?:(\\d+)h )?(\\d+)m (\\d+)s");
   // The first column is the folder, and its name can have a bar too.
   private static final Pattern DISK_ROW = Pattern.compile(
      "^(.*)\\|([^|\\r\\n]*)\\| *([\\d.]+[kMGT]?|---)\\| *([\\d.]+[kMGT]?|---)\\| *(\\d+%|---)\\|([^|\\r\\n]*)$", Pattern.MULTILINE
   );
   private static final Pattern PORT_ROW = Pattern.compile("^([^|\\r\\n]+)\\| *(\\d+)\\|(\\w+)(?: ([A-Z+]+))?[ \\r]*$", Pattern.MULTILINE);
   private static final String UNITS = "kMGT";
   private final ConsoleMessage consoleMessage;
   private final Runnable onAnswer;
   private final Question<Long> startTime = new Question<>("runinfo", CoreInfo::readStartTime);
   private final Question<List<Volume>> volumes = new Question<>("diskinfo", CoreInfo::readVolumes);
   private final Question<List<Port>> ports = new Question<>("portinfo", CoreInfo::readPorts);

   /** A disk, with the folders of the core that are in it. The sizes are in bytes, or UNKNOWN. */
   public record Volume(long used, long free, int percentFree, List<Folder> folders) {
      private static final int LOW_PERCENT = 10;

      public boolean isKnown() {
         return this.percentFree != UNKNOWN;
      }

      public boolean isLow() {
         return this.isKnown() && this.percentFree < LOW_PERCENT;
      }
   }

   public record Folder(String path, String use) {
   }

   /** The transport is TCP, UDP or TCP+UDP, or empty if the core does not say it. */
   public record Port(String network, String service, int number, String transport) {
   }

   // The answers come in another thread, which runs onAnswer.
   public CoreInfo(ConsoleMessage consoleMessage, Runnable onAnswer) {
      this.consoleMessage = consoleMessage;
      this.onAnswer = onAnswer;
   }

   public Question<Long> getStartTime() {
      return this.startTime;
   }

   // The core looks at all its disks to answer, and everything else waits for one that is slow.
   public Question<List<Volume>> getVolumes() {
      return this.volumes;
   }

   public Question<List<Port>> getPorts() {
      return this.ports;
   }

   private static Long readStartTime(String text) {
      Matcher matcher = UPTIME.matcher(text);
      if (!matcher.find()) {
         return null;
      }

      long hours = toLong(matcher.group(1)) * 24 + toLong(matcher.group(2));
      long seconds = (hours * 60 + toLong(matcher.group(3))) * 60 + toLong(matcher.group(4));
      return System.currentTimeMillis() - seconds * 1000;
   }

   private static long toLong(String digits) {
      return digits == null ? 0 : Long.parseLong(digits);
   }

   // The core has a row for each folder and does not say which ones are in the same disk: they are the ones with the
   // same figures.
   private static List<Volume> readVolumes(String text) {
      List<Volume> volumes = new ArrayList<>();
      List<DiskRow> firstRows = new ArrayList<>();
      Matcher matcher = DISK_ROW.matcher(text);
      while (matcher.find()) {
         DiskRow row = new DiskRow(Size.read(matcher.group(3)), Size.read(matcher.group(4)), matcher.group(5), matcher.group(6).trim());
         Folder folder = new Folder(matcher.group(1).stripTrailing(), matcher.group(2).trim());
         int index = 0;
         while (index < firstRows.size() && !firstRows.get(index).isSameDisk(row)) {
            index++;
         }

         if (index == firstRows.size()) {
            int percentFree = row.percent.equals("---") ? UNKNOWN : Integer.parseInt(row.percent.replace("%", ""));
            firstRows.add(row);
            volumes.add(new Volume(row.used.bytes, row.free.bytes, percentFree, new ArrayList<>()));
         }

         volumes.get(index).folders.add(folder);
      }

      return volumes.isEmpty() ? null : volumes;
   }

   private static List<Port> readPorts(String text) {
      List<Port> ports = new ArrayList<>();
      Matcher matcher = PORT_ROW.matcher(text);
      while (matcher.find()) {
         String transport = matcher.group(4);
         boolean known = transport != null && (transport.contains("TCP") || transport.contains("UDP"));
         ports.add(new Port(matcher.group(1).trim(), matcher.group(3), Integer.parseInt(matcher.group(2)), known ? transport : ""));
      }

      return ports.isEmpty() ? null : ports;
   }

   private record DiskRow(Size used, Size free, String percent, String fileSystem) {
      private boolean isSameDisk(DiskRow other) {
         return this.used.bytes != UNKNOWN && this.fileSystem.equals(other.fileSystem) && this.used.isNear(other.used) && this.free.isNear(other.free);
      }
   }

   // With the smallest change that the text can show: the core writes in the disk between one row and the next.
   private record Size(long bytes, long step) {
      private static final long EXACT_STEP = 16 * 1024 * 1024;

      private static Size read(String text) {
         int unit = UNITS.indexOf(text.charAt(text.length() - 1));
         if (text.equals("---")) {
            return new Size(UNKNOWN, 0);
         } else if (unit < 0) {
            return new Size((long)Double.parseDouble(text), EXACT_STEP);
         }

         double factor = Math.pow(1024, unit + 1);
         int decimals = text.length() - 2 - text.indexOf('.');
         return new Size(
            Math.round(Double.parseDouble(text.substring(0, text.length() - 1)) * factor), (long)Math.ceil(factor * 1.01 / Math.pow(10, decimals))
         );
      }

      private boolean isNear(Size other) {
         return other.bytes != UNKNOWN && Math.abs(this.bytes - other.bytes) <= Math.max(this.step, other.step);
      }
   }

   /** One of the commands, with its last answer. */
   public class Question<T> {
      private final String command;
      private final Function<String, T> reader;
      private volatile boolean waiting;
      private volatile T answer;
      private volatile long answerTime;

      private Question(String command, Function<String, T> reader) {
         this.command = command;
         this.reader = reader;
      }

      public void ask() {
         if (!this.waiting) {
            this.waiting = true;
            CoreInfo.this.consoleMessage.ask(this.command, this::read);
         }
      }

      public void askIfOlderThan(long milliseconds) {
         if (this.answerTime == 0 || System.currentTimeMillis() - this.answerTime > milliseconds) {
            this.ask();
         }
      }

      private void read(String text) {
         this.answer = this.reader.apply(text);
         this.answerTime = System.currentTimeMillis();
         this.waiting = false;
         CoreInfo.this.onAnswer.run();
      }

      public boolean isWaiting() {
         return this.waiting;
      }

      // Null if there is none, or if it is not understood.
      public T getAnswer() {
         return this.answer;
      }

      // 0 if there is none.
      public long getAnswerTime() {
         return this.answerTime;
      }
   }
}
