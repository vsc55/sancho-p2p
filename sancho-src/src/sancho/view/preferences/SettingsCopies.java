package sancho.view.preferences;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.security.GeneralSecurityException;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import sancho.utility.PasswordCipher;
import sancho.utility.VersionInfo;
import sancho.view.utility.SResources;

/**
 * The copies of the file of the settings. They are exact, and never changed. The ones that are made before another version
 * changes the settings are in the "backup" folder beside the file, which keeps the last ones. The scheduled ones and the
 * ones that the user makes can be in another folder, and have their own rules.
 */
class SettingsCopies {
   // The versions before 0.9.20 did not write their number, and nothing else in the file tells which one it was.
   static final String NO_VERSION = "unknown-version";
   private static final String EXTENSION = ".pref";
   private static final int MAX_VERSION_COPIES = 5;
   private static final DateTimeFormatter NAME_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss", Locale.ROOT);
   static final DateTimeFormatter SHOWN_DAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
   static final DateTimeFormatter SHOWN_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

   enum Kind {
      SCHEDULED("scheduled-"),
      MANUAL("manual-"),
      VERSION("");

      private final String prefix;

      Kind(String prefix) {
         this.prefix = prefix;
      }

      String getText() {
         return SResources.getString("copies.kind." + this.name().toLowerCase(Locale.ROOT));
      }

      String getInfoKey() {
         return "copies.kindInfo." + this.name().toLowerCase(Locale.ROOT);
      }
   }

   /** Why a scheduled copy is kept: it is one of the last ones, or the last one of a day, a week or a month. */
   enum Rule {
      LAST("copyKeepLast", copy -> copy),
      DAY("copyKeepDays", copy -> copy.time().toLocalDate()),
      WEEK("copyKeepWeeks", copy -> copy.time().toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))),
      MONTH("copyKeepMonths", copy -> YearMonth.from(copy.time()));

      final String preference;
      private final Function<Copy, Object> period;

      Rule(String preference, Function<Copy, Object> period) {
         this.preference = preference;
         this.period = period;
      }

      String getText() {
         return SResources.getString("copies.rule." + this.name().toLowerCase(Locale.ROOT));
      }
   }

   // The version is "0" if it is not known.
   record Copy(File file, Kind kind, String version, LocalDateTime time, int number) {
      String getShownVersion() {
         return this.version.equals("0") ? SResources.getString("dlg.newer.unknown") : this.version;
      }

      String getShownTime() {
         return this.time.format(SHOWN_TIME);
      }
   }

   private static final Comparator<Copy> BY_TIME = Comparator.comparing(Copy::time).thenComparingInt(Copy::number);
   private static final Comparator<Copy> BY_VERSION = (copy, other) ->
      VersionInfo.isNewer(copy.version(), other.version()) ? 1 : VersionInfo.isNewer(other.version(), copy.version()) ? -1 : 0;
   private final File file;
   private final File backupFolder;
   private final Pattern names;

   SettingsCopies(File file) {
      this.file = file;
      this.backupFolder = new File(file.getParentFile(), "backup");
      // With a number if there are several in the same second.
      this.names = Pattern.compile(
         "(scheduled-|manual-|)" + Pattern.quote(this.getBaseName()) + "-(.+?)-(\\d{4}-\\d\\d-\\d\\d_\\d\\d-\\d\\d-\\d\\d)(?:-(\\d{1,9}))?" + Pattern.quote(EXTENSION)
      );
   }

   File getBackupFolder() {
      return this.backupFolder;
   }

   // The one for the scheduled and manual copies. Without another one, they are with the rest.
   File getFolder(String chosenFolder) {
      return chosenFolder.isBlank() ? this.backupFolder : new File(chosenFolder.trim());
   }

   private String getBaseName() {
      String name = this.file.getName();
      return name.endsWith(EXTENSION) ? name.substring(0, name.length() - EXTENSION.length()) : name;
   }

   // All the ones that can be used, the last ones first.
   List<Copy> getCopies(String chosenFolder) {
      List<Copy> copies = readFolder(this.backupFolder);
      File folder = this.getFolder(chosenFolder);
      if (!isSameFolder(folder, this.backupFolder)) {
         copies.addAll(this.readFolder(folder));
      }

      // The damaged files and the ones with passwords that could not be read have no version.
      copies.removeIf(copy -> !Character.isDigit(copy.version().charAt(0)));
      copies.sort(BY_TIME.reversed());
      return copies;
   }

   private static boolean isSameFolder(File folder, File other) {
      try {
         return folder.getCanonicalFile().equals(other.getCanonicalFile());
      } catch (IOException exception) {
         return folder.getAbsoluteFile().equals(other.getAbsoluteFile());
      }
   }

   // The ones of this version and, after them, the ones of the versions before it. The last ones go first.
   List<Copy> getCopiesFor(String version, String chosenFolder) {
      List<Copy> copies = this.getCopies(chosenFolder);
      copies.removeIf(copy -> VersionInfo.isNewer(copy.version(), version));
      copies.sort(BY_VERSION.thenComparing(BY_TIME).reversed());
      return copies;
   }

   private List<Copy> readFolder(File folder) {
      List<Copy> copies = new ArrayList<>();
      File[] files = folder.listFiles(File::isFile);
      if (files != null) {
         for (File candidate : files) {
            Copy copy = this.readName(candidate);
            if (copy != null) {
               copies.add(copy);
            }
         }
      }

      return copies;
   }

   // Null if Sancho does not give that name.
   private Copy readName(File candidate) {
      Matcher matcher = this.names.matcher(candidate.getName());
      if (!matcher.matches()) {
         return null;
      }

      try {
         Kind kind = matcher.group(1).equals(Kind.SCHEDULED.prefix) ? Kind.SCHEDULED : matcher.group(1).equals(Kind.MANUAL.prefix) ? Kind.MANUAL : Kind.VERSION;
         String version = matcher.group(2).equals(NO_VERSION) ? "0" : matcher.group(2);
         int number = matcher.group(4) == null ? 1 : Integer.parseInt(matcher.group(4));
         return new Copy(candidate, kind, version, LocalDateTime.parse(matcher.group(3), NAME_TIME), number);
      } catch (DateTimeParseException exception) {
         return null;
      }
   }

   // The label is the version that wrote the settings, or what is wrong with them.
   File makeVersionCopy(String label) throws IOException {
      List<Copy> copies = this.readFolder(this.backupFolder);
      copies.removeIf(copy -> copy.kind() != Kind.VERSION);

      for (Copy copy : copies) {
         if (Files.mismatch(this.file.toPath(), copy.file().toPath()) == -1L) {
            return copy.file();
         }
      }

      File newCopy = this.makeCopy(Kind.VERSION, label, this.backupFolder).file();
      copies.sort(Comparator.comparingLong((Copy copy) -> copy.file().lastModified()).reversed());

      for (int index = MAX_VERSION_COPIES - 1; index < copies.size(); index++) {
         copies.get(index).file().delete();
      }

      return newCopy;
   }

   Copy makeCopy(Kind kind, String label, File folder) throws IOException {
      Path source = this.file.toPath();
      Files.createDirectories(folder.toPath());
      LocalDateTime time = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
      String name = kind.prefix + this.getBaseName() + "-" + label + "-" + time.format(NAME_TIME);
      File copy = new File(folder, name + EXTENSION);
      int number = 1;

      while (copy.exists()) {
         number++;
         copy = new File(folder, name + "-" + number + EXTENSION);
      }

      try {
         // The file has passwords: nobody else can read the copy if they cannot read the file.
         Files.createFile(copy.toPath());
         copyPermissions(source, copy.toPath());
         Files.copy(source, copy.toPath(), StandardCopyOption.REPLACE_EXISTING);
         copyPermissions(source, copy.toPath());
      } catch (IOException exception) {
         Files.deleteIfExists(copy.toPath());
         throw exception;
      }

      return new Copy(copy, kind, label, time, number);
   }

   static void copyPermissions(Path source, Path target) throws IOException {
      PosixFileAttributeView sourceView = Files.getFileAttributeView(source, PosixFileAttributeView.class);
      // The folder of the copies can be in a disk without permissions.
      if (sourceView != null && Files.getFileAttributeView(target, PosixFileAttributeView.class, LinkOption.NOFOLLOW_LINKS) != null) {
         Files.setPosixFilePermissions(target, sourceView.readAttributes().permissions());
      }
   }

   // The file has a date, and the passwords are encrypted in another way each time, so it is not enough to compare the bytes.
   boolean hasSameSettings(Copy copy) {
      try {
         return readSettings(this.file).equals(readSettings(copy.file()));
      } catch (IOException | IllegalArgumentException exception) {
         return false;
      }
   }

   private static Properties readSettings(File settingsFile) throws IOException {
      Properties properties = new Properties();
      properties.load(new ByteArrayInputStream(Files.readAllBytes(settingsFile.toPath())));

      for (String name : properties.stringPropertyNames()) {
         String value = properties.getProperty(name);
         if (SettingsStore.isPasswordName(name) && PasswordCipher.isEncrypted(value)) {
            try {
               properties.setProperty(name, PasswordCipher.decrypt(value));
            } catch (IOException | GeneralSecurityException exception) {
               // It stays encrypted, and then it is different.
            }
         }
      }

      return properties;
   }

   static Copy getLast(List<Copy> copies, Kind kind) {
      return copies.stream().filter(copy -> copy.kind() == kind).max(BY_TIME).orElse(null);
   }

   // The scheduled copies, each one with the rules that keep it. The periods without copies do not count.
   static Map<Copy, Set<Rule>> getRules(List<Copy> copies, ToIntFunction<Rule> counts) {
      List<Copy> scheduled = new ArrayList<>(copies);
      scheduled.removeIf(copy -> copy.kind() != Kind.SCHEDULED);
      scheduled.sort(BY_TIME.reversed());
      Map<Copy, Set<Rule>> keptBy = new LinkedHashMap<>();
      scheduled.forEach(copy -> keptBy.put(copy, EnumSet.noneOf(Rule.class)));

      for (Rule rule : Rule.values()) {
         Set<Object> periods = new HashSet<>();

         for (Copy copy : scheduled) {
            if (periods.size() < counts.applyAsInt(rule) && periods.add(rule.period.apply(copy))) {
               keptBy.get(copy).add(rule);
            }
         }
      }

      return keptBy;
   }

   static void removeOldScheduled(List<Copy> copies, ToIntFunction<Rule> counts) {
      getRules(copies, counts).forEach((copy, rules) -> {
         if (rules.isEmpty()) {
            copy.file().delete();
         }
      });
   }
}
