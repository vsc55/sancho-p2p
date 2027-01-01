package sancho.view.preferences;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.security.GeneralSecurityException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.eclipse.jface.preference.PreferenceStore;
import org.eclipse.jface.window.Window;
import org.eclipse.swt.widgets.Shell;
import sancho.utility.PasswordCipher;
import sancho.utility.VersionInfo;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.dialogs.NoticeDialog;
import sancho.view.utility.dialogs.QuestionDialog;

/**
 * The file with the settings of Sancho. It has the version that wrote it, and when another version opens it, the file is
 * copied first to the "backup" folder beside it, so that it is possible to go back to the version before. The passwords are
 * encrypted in the file, and only there.
 */
class SettingsStore extends PreferenceStore {
   private static final String VERSION = "settingsVersion";
   // The versions before 0.9.20 did not write their number, and nothing else in the file tells which one it was.
   private static final String NO_VERSION = "unknown-version";
   private static final String EXTENSION = ".pref";
   private static final int MAX_COPIES = 5;
   private static final DateTimeFormatter COPY_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss", Locale.ROOT);
   // With a number if there are several in the same second.
   private static final String COPY_TIME_PATTERN = "(\\d{4}-\\d\\d-\\d\\d(?:_\\d\\d-\\d\\d-\\d\\d)?)(?:-(\\d{1,9}))?";
   private static final DateTimeFormatter SHOWN_DAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
   private static final DateTimeFormatter SHOWN_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
   // The answers about newer settings. The other ones are the number of the copy.
   static final int OPEN_ANYWAY = -1;
   static final int QUIT = -2;
   private static final Pattern PASSWORD_NAMES = Pattern.compile("hm_\\d+_(password|ssh_pass|ssh_proxy_pass)");

   private enum Problem {
      NOT_COPIED("dlg.settings.copy", "dlg.settings.copyInfo", "dlg.settings.copyText"),
      NOT_READ("dlg.settings.read", "dlg.settings.defaults", "dlg.settings.readText"),
      DAMAGED("dlg.settings.damaged", "dlg.settings.defaults", "dlg.settings.damagedText"),
      NO_PASSWORDS("dlg.settings.passwords", "dlg.settings.passwordsInfo", "dlg.settings.passwordsText");

      private final String headingKey;
      private final String infoKey;
      private final String textKey;

      Problem(String headingKey, String infoKey, String textKey) {
         this.headingKey = headingKey;
         this.infoKey = infoKey;
         this.textKey = textKey;
      }
   }

   private interface Content {
      void writeTo(OutputStream output) throws IOException;
   }

   // One that can be used. The version is "0" if it is not known.
   record Copy(File file, String version, String time, int number) {
      private boolean isNewerThan(Copy other) {
         return VersionInfo.isNewer(this.version, other.version);
      }

      private String getShownVersion() {
         return this.version.equals("0") ? SResources.getString("dlg.newer.unknown") : this.version;
      }

      private String getShownTime() {
         try {
            // The first ones had only the day.
            return this.time.contains("_") ? LocalDateTime.parse(this.time, COPY_TIME).format(SHOWN_TIME) : LocalDate.parse(this.time).format(SHOWN_DAY);
         } catch (DateTimeParseException exception) {
            return this.time;
         }
      }
   }

   private final File file;
   private final File backupFolder;
   private boolean saveAllowed = true;
   private Problem problem;
   private File problemFile;

   SettingsStore(String fileName) {
      super(fileName);
      this.file = new File(fileName).getAbsoluteFile();
      this.backupFolder = new File(this.file.getParentFile(), "backup");
   }

   // Returns false if the user does not want to open them. Only fails if there is no file and it cannot be created.
   boolean open(String version, boolean canAsk) throws IOException {
      if (!this.file.exists()) {
         this.setValue(VERSION, version);
         this.save();
         return true;
      }

      try {
         this.load();
      } catch (IOException exception) {
         // It can be a passing problem, so the file is left as it is.
         exception.printStackTrace();
         this.saveAllowed = false;
         this.setProblem(Problem.NOT_READ, this.file);
         return true;
      } catch (IllegalArgumentException exception) {
         exception.printStackTrace();
         this.openDamaged(version);
         return true;
      }

      if (canAsk && VersionInfo.isNewer(this.getString(VERSION), version)) {
         List<Copy> copies = this.findCopiesFor(version);
         int answer = this.askAboutNewer(this.getString(VERSION), version, copies);
         if (answer == QUIT) {
            return false;
         }

         if (answer != OPEN_ANYWAY) {
            this.useCopy(copies.get(answer).file());
         }
      }

      boolean hasPlainPasswords = this.decryptPasswords();
      if (!this.getString(VERSION).equals(version)) {
         this.changeVersion(version);
      } else if (hasPlainPasswords) {
         this.save();
      }

      return true;
   }

   // Returns the number of the copy to use, OPEN_ANYWAY or QUIT.
   int askAboutNewer(String fileVersion, String version, List<Copy> copies) {
      // It is the first window, before anything else is loaded.
      SResources.initialize();
      QuestionDialog dialog = new QuestionDialog(
         null,
         HeaderDialog.Tone.WARNING,
         DialogIcon.CLOCK,
         SResources.getString("dlg.newer.heading"),
         HeaderDialog.format("dlg.newer.info", fileVersion, version),
         SResources.getString(copies.isEmpty() ? "b.openAnyway" : "b.useCopy")
      );
      dialog.withCancel("b.quit");
      if (copies.isEmpty()) {
         return dialog.withText(SResources.getString("dlg.newer.text")).open() == Window.OK ? OPEN_ANYWAY : QUIT;
      }

      if (copies.size() == 1) {
         dialog.withText(HeaderDialog.format("dlg.newer.copyText", copies.get(0).file().getName()));
      } else {
         dialog.withText(SResources.getString("dlg.newer.chooseText"));
         List<List<String>> rows = new ArrayList<>();
         copies.forEach(copy -> rows.add(List.of(copy.getShownVersion(), copy.getShownTime())));
         dialog.withRows(List.of("servers.version", "status.time"), rows);
      }

      int answer = dialog.withOther("b.openAnyway").open();
      return answer == Window.OK ? dialog.getSelectedRow() : answer == QuestionDialog.OTHER ? OPEN_ANYWAY : QUIT;
   }

   // The ones of this version and, after them, the ones of the versions before it. The last ones go first.
   private List<Copy> findCopiesFor(String version) {
      List<Copy> copies = new ArrayList<>();

      for (File copyFile : this.getCopies()) {
         Copy copy = this.readName(copyFile);
         if (copy != null && !VersionInfo.isNewer(copy.version(), version)) {
            copies.add(copy);
         }
      }

      Comparator<Copy> byVersion = (copy, other) -> copy.isNewerThan(other) ? 1 : other.isNewerThan(copy) ? -1 : 0;
      copies.sort(byVersion.thenComparing(Copy::time).thenComparingInt(Copy::number).reversed());
      return copies;
   }

   // Null for the damaged files and the ones with passwords that could not be read.
   private Copy readName(File copyFile) {
      Matcher matcher = this.getCopyNames().matcher(copyFile.getName());
      if (!matcher.matches()) {
         return null;
      }

      String version = matcher.group(1).equals(NO_VERSION) ? "0" : matcher.group(1);
      int number = matcher.group(3) == null ? 1 : Integer.parseInt(matcher.group(3));
      return Character.isDigit(version.charAt(0)) ? new Copy(copyFile, version, matcher.group(2), number) : null;
   }

   // The newer settings are kept as another copy.
   private void useCopy(File copy) {
      try {
         // Read before, because it can be the oldest one, which is removed when there are too many.
         byte[] settings = Files.readAllBytes(copy.toPath());
         new Properties().load(new ByteArrayInputStream(settings));
         this.makeCopy(this.getFileVersion());
         this.write(output -> output.write(settings));

         for (String name : this.preferenceNames()) {
            this.setToDefault(name);
         }

         this.load();
      } catch (IOException | IllegalArgumentException exception) {
         // They are opened as they are.
         exception.printStackTrace();
         this.setProblem(Problem.NOT_COPIED, this.backupFolder);
      }
   }

   private String getFileVersion() {
      String version = this.getString(VERSION).replaceAll("[^A-Za-z0-9.-]", "_");
      return version.isEmpty() ? NO_VERSION : version;
   }

   private boolean isPassword(String name) {
      return PASSWORD_NAMES.matcher(name).matches() && !this.getString(name).isEmpty();
   }

   // Returns if there was one without encryption: an older version or the user wrote it.
   private boolean decryptPasswords() {
      boolean hasPlainPasswords = false;
      boolean failed = false;

      for (String name : this.preferenceNames()) {
         if (this.isPassword(name)) {
            String text = this.getString(name);
            if (PasswordCipher.isEncrypted(text)) {
               try {
                  this.setValue(name, PasswordCipher.decrypt(text));
               } catch (IOException | GeneralSecurityException exception) {
                  exception.printStackTrace();
                  this.setToDefault(name);
                  failed = true;
               }
            } else {
               hasPlainPasswords = true;
            }
         }
      }

      if (failed) {
         this.keepUnreadablePasswords();
      }

      return hasPlainPasswords;
   }

   // The file may be from another computer, where they can still be read.
   private void keepUnreadablePasswords() {
      try {
         this.setProblem(Problem.NO_PASSWORDS, this.makeCopy("passwords"));
      } catch (IOException exception) {
         exception.printStackTrace();
         this.saveAllowed = false;
         this.setProblem(Problem.NO_PASSWORDS, this.file);
      }
   }

   private void openDamaged(String version) {
      for (String name : this.preferenceNames()) {
         this.setToDefault(name);
      }

      try {
         this.setProblem(Problem.DAMAGED, this.makeCopy("damaged"));
         this.setValue(VERSION, version);
      } catch (IOException exception) {
         exception.printStackTrace();
         this.saveAllowed = false;
         this.setProblem(Problem.NOT_READ, this.file);
      }
   }

   private void changeVersion(String version) {
      boolean isEmpty = this.preferenceNames().length == 0;

      try {
         if (!isEmpty) {
            this.makeCopy(this.getFileVersion());
         }

         // Saved now, before anything of the old version is changed, so that the copy is made only once.
         this.setValue(VERSION, version);
         this.save();
      } catch (IOException exception) {
         exception.printStackTrace();
         if (!this.getString(VERSION).equals(version)) {
            this.setValue(VERSION, version);
            this.setProblem(Problem.NOT_COPIED, this.backupFolder);
         }
      }
   }

   private void setProblem(Problem problem, File problemFile) {
      this.problem = problem;
      this.problemFile = problemFile;
   }

   void showProblem(Shell shell) {
      if (this.problem != null) {
         NoticeDialog.openProblem(
            shell,
            SResources.getString(this.problem.headingKey),
            SResources.getString(this.problem.infoKey),
            HeaderDialog.format(this.problem.textKey, this.problemFile.getPath())
         );
         this.problem = null;
      }
   }

   private File makeCopy(String version) throws IOException {
      Path source = this.file.toPath();

      for (File copy : this.getCopies()) {
         if (Files.mismatch(source, copy.toPath()) == -1L) {
            return copy;
         }
      }

      Files.createDirectories(this.backupFolder.toPath());
      String name = this.getBaseName() + "-" + version + "-" + LocalDateTime.now().format(COPY_TIME);
      File copy = new File(this.backupFolder, name + EXTENSION);

      for (int number = 2; copy.exists(); number++) {
         copy = new File(this.backupFolder, name + "-" + number + EXTENSION);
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

      this.removeOldCopies(copy);
      return copy;
   }

   private void removeOldCopies(File newCopy) {
      List<File> copies = this.getCopies();
      copies.remove(newCopy);
      copies.sort(Comparator.comparingLong(File::lastModified).reversed());

      for (int index = MAX_COPIES - 1; index < copies.size(); index++) {
         copies.get(index).delete();
      }
   }

   // Only the ones with the name that Sancho gives them.
   private List<File> getCopies() {
      Pattern names = this.getCopyNames();
      File[] files = this.backupFolder.listFiles(candidate -> candidate.isFile() && names.matcher(candidate.getName()).matches());
      return files == null ? new ArrayList<>() : new ArrayList<>(List.of(files));
   }

   private Pattern getCopyNames() {
      return Pattern.compile(Pattern.quote(this.getBaseName()) + "-(.+?)-" + COPY_TIME_PATTERN + Pattern.quote(EXTENSION));
   }

   private String getBaseName() {
      String name = this.file.getName();
      return name.endsWith(EXTENSION) ? name.substring(0, name.length() - EXTENSION.length()) : name;
   }

   @Override
   public void save(OutputStream output, String header) throws IOException {
      Properties properties = new Properties();

      for (String name : this.preferenceNames()) {
         // The names include the ones that only have their default value, which must be able to change in another version.
         if (this.isDefault(name)) {
            continue;
         }

         String value = this.getString(name);
         if (this.isPassword(name)) {
            try {
               value = PasswordCipher.encrypt(value);
            } catch (IOException | GeneralSecurityException exception) {
               // Better to ask for it again than to write it as it is.
               exception.printStackTrace();
               continue;
            }
         }

         properties.setProperty(name, value);
      }

      properties.store(output, header);
   }

   @Override
   public void save() throws IOException {
      if (this.saveAllowed) {
         this.write(output -> this.save(output, null));
      }
   }

   // Written apart and changed at the end, so that the settings are not lost if it stops halfway.
   private void write(Content content) throws IOException {
      boolean exists = this.file.exists();
      Path target = exists ? this.file.toPath().toRealPath() : this.file.toPath();
      Path folder = target.getParent();
      if (exists && !Files.isWritable(target) || !Files.isWritable(folder)) {
         this.writeDirectly(content);
         return;
      }

      Path temporary = Files.createTempFile(folder, this.file.getName(), ".tmp");

      try {
         try (FileOutputStream output = new FileOutputStream(temporary.toFile())) {
            content.writeTo(output);
            output.getFD().sync();
         }

         if (exists) {
            copyPermissions(target, temporary);
         }

         try {
            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (IOException exception) {
            // Some disks cannot do it, or another program has the file open.
            this.writeDirectly(content);
         }
      } finally {
         Files.deleteIfExists(temporary);
      }
   }

   private void writeDirectly(Content content) throws IOException {
      try (FileOutputStream output = new FileOutputStream(this.file)) {
         content.writeTo(output);
      }
   }

   private static void copyPermissions(Path source, Path target) throws IOException {
      PosixFileAttributeView sourceView = Files.getFileAttributeView(source, PosixFileAttributeView.class);
      if (sourceView != null) {
         Files.setPosixFilePermissions(target, sourceView.readAttributes().permissions());
      }
   }
}
