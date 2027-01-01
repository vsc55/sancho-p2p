package sancho.view.preferences;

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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;
import java.util.regex.Pattern;
import org.eclipse.jface.preference.PreferenceStore;
import org.eclipse.swt.widgets.Shell;
import sancho.utility.PasswordCipher;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.dialogs.NoticeDialog;

/**
 * The file with the settings of Sancho. It has the version that wrote it, and when another version opens it, the file is
 * copied first to the "backup" folder beside it, so that it is possible to go back to the version before. The passwords are
 * encrypted in the file, and only there.
 */
class SettingsStore extends PreferenceStore {
   private static final String VERSION = "settingsVersion";
   // The first version that writes its number is 0.9.20.
   private static final String NO_VERSION = "before-0.9.20";
   private static final String EXTENSION = ".pref";
   private static final int MAX_COPIES = 5;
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

   // Only fails if there is no file and it cannot be created.
   void open(String version) throws IOException {
      if (!this.file.exists()) {
         this.setValue(VERSION, version);
         this.save();
         return;
      }

      try {
         this.load();
      } catch (IOException exception) {
         // It can be a passing problem, so the file is left as it is.
         exception.printStackTrace();
         this.saveAllowed = false;
         this.setProblem(Problem.NOT_READ, this.file);
         return;
      } catch (IllegalArgumentException exception) {
         exception.printStackTrace();
         this.openDamaged(version);
         return;
      }

      boolean hasPlainPasswords = this.decryptPasswords();
      if (!this.getString(VERSION).equals(version)) {
         this.changeVersion(version);
      } else if (hasPlainPasswords) {
         this.save();
      }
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
      String oldVersion = this.getString(VERSION).replaceAll("[^A-Za-z0-9.-]", "_");

      try {
         if (!isEmpty) {
            this.makeCopy(oldVersion.isEmpty() ? NO_VERSION : oldVersion);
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
      String name = this.getBaseName() + "-" + version + "-" + LocalDate.now();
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
      Pattern names = Pattern.compile(Pattern.quote(this.getBaseName()) + "-.+-\\d{4}-\\d\\d-\\d\\d(-\\d+)?" + Pattern.quote(EXTENSION));
      File[] files = this.backupFolder.listFiles(candidate -> candidate.isFile() && names.matcher(candidate.getName()).matches());
      return files == null ? new ArrayList<>() : new ArrayList<>(List.of(files));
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

   // Written apart and changed at the end, so that the settings are not lost if it stops halfway.
   @Override
   public void save() throws IOException {
      if (!this.saveAllowed) {
         return;
      }

      boolean exists = this.file.exists();
      Path target = exists ? this.file.toPath().toRealPath() : this.file.toPath();
      Path folder = target.getParent();
      if (exists && !Files.isWritable(target) || !Files.isWritable(folder)) {
         super.save();
         return;
      }

      Path temporary = Files.createTempFile(folder, this.file.getName(), ".tmp");

      try {
         try (FileOutputStream output = new FileOutputStream(temporary.toFile())) {
            this.save(output, null);
            output.getFD().sync();
         }

         if (exists) {
            copyPermissions(target, temporary);
         }

         try {
            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (IOException exception) {
            // Some disks cannot do it, or another program has the file open.
            super.save();
         }
      } finally {
         Files.deleteIfExists(temporary);
      }
   }

   private static void copyPermissions(Path source, Path target) throws IOException {
      PosixFileAttributeView sourceView = Files.getFileAttributeView(source, PosixFileAttributeView.class);
      if (sourceView != null) {
         Files.setPosixFilePermissions(target, sourceView.readAttributes().permissions());
      }
   }
}
