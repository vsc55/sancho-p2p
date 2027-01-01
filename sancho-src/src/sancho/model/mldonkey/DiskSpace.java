package sancho.model.mldonkey;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** What the core cannot do because its disk is full. It only says so with English texts of the console. */
public class DiskSpace {
   public enum Problem {
      DOWNLOADS("sl.disk.downloads"),
      SETTINGS("sl.disk.settings"),
      LOG("sl.disk.log"),
      SHUTDOWN("sl.disk.shutdown");

      private final String textKey;

      Problem(String textKey) {
         this.textKey = textKey;
      }

      public String getTextKey() {
         return this.textKey;
      }
   }

   // When it happens, once an hour while it lasts, and once when there is space again. Only the last part says
   // what it is about, because the name of the folder can be any.
   private static final Pattern CHANGE = Pattern.compile("^WARNING: .* (is full|has enough space again), MLDonkey ([^\\r\\n]*)", Pattern.MULTILINE);
   // When connecting, if it was full already.
   private static final Pattern STARTUP = Pattern.compile("^(Temp|Base|Logfile) directory is full, ", Pattern.MULTILINE);
   private volatile Set<Problem> problems = Collections.emptySet();

   public Set<Problem> getProblems() {
      return this.problems;
   }

   // In each connection the core sends how it is, and then repeats its last texts in order, so the last one is right.
   // Returns whether something changed.
   boolean read(String text) {
      Set<Problem> newProblems = EnumSet.noneOf(Problem.class);
      newProblems.addAll(this.problems);
      Matcher matcher = CHANGE.matcher(text);
      while (matcher.find()) {
         Problem problem = getProblem(matcher.group(2));
         if (problem != null && matcher.group(1).equals("is full")) {
            newProblems.add(problem);
         } else if (problem != null) {
            newProblems.remove(problem);
         }
      }

      matcher = STARTUP.matcher(text);
      while (matcher.find()) {
         String folder = matcher.group(1);
         newProblems.add(folder.equals("Temp") ? Problem.DOWNLOADS : folder.equals("Base") ? Problem.SETTINGS : Problem.LOG);
      }

      if (newProblems.equals(this.problems)) {
         return false;
      }

      this.problems = Collections.unmodifiableSet(newProblems);
      return true;
   }

   private static Problem getProblem(String action) {
      if (action.startsWith("queues all downloads") || action.startsWith("unqueues all downloads")) {
         return Problem.DOWNLOADS;
      } else if (action.startsWith("base directory")) {
         return Problem.SETTINGS;
      } else if (action.startsWith("logdirectory")) {
         return Problem.LOG;
      } else {
         return action.startsWith("shuts down") ? Problem.SHUTDOWN : null;
      }
   }
}
