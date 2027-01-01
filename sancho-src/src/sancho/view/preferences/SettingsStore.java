package sancho.view.preferences;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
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
 * copied first, so that it is possible to go back to the version before. The passwords are encrypted in the file, and only
 * there.
 */
class SettingsStore extends PreferenceStore {
   private static final String VERSION = "settingsVersion";
   private static final String FOLDER = "copyFolder";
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

   private final File file;
   private final SettingsCopies copies;
   private volatile boolean saveAllowed = true;
   private Problem problem;
   private File problemFile;

   SettingsStore(String fileName) {
      super(fileName);
      this.file = new File(fileName).getAbsoluteFile();
      this.copies = new SettingsCopies(this.file);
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
         List<SettingsCopies.Copy> usableCopies = this.copies.getCopiesFor(version, this.getString(FOLDER));
         int answer = this.askAboutNewer(this.getString(VERSION), version, usableCopies);
         if (answer == QUIT) {
            return false;
         }

         if (answer != OPEN_ANYWAY) {
            this.useCopy(usableCopies.get(answer).file());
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
   int askAboutNewer(String fileVersion, String version, List<SettingsCopies.Copy> usableCopies) {
      // It is the first window, before anything else is loaded.
      SResources.initialize();
      QuestionDialog dialog = new QuestionDialog(
         null,
         HeaderDialog.Tone.WARNING,
         DialogIcon.CLOCK,
         SResources.getString("dlg.newer.heading"),
         HeaderDialog.format("dlg.newer.info", fileVersion, version),
         SResources.getString(usableCopies.isEmpty() ? "b.openAnyway" : "b.useCopy")
      );
      dialog.withCancel("b.quit");
      if (usableCopies.isEmpty()) {
         return dialog.withText(SResources.getString("dlg.newer.text")).open() == Window.OK ? OPEN_ANYWAY : QUIT;
      }

      if (usableCopies.size() == 1) {
         dialog.withText(HeaderDialog.format("dlg.newer.copyText", usableCopies.get(0).file().getName()));
      } else {
         dialog.withText(SResources.getString("dlg.newer.chooseText"));
         List<List<String>> rows = new ArrayList<>();
         usableCopies.forEach(copy -> rows.add(List.of(copy.getShownVersion(), copy.kind().getText(), copy.getShownTime())));
         dialog.withRows(List.of("servers.version", "status.type", "status.time"), rows);
      }

      int answer = dialog.withOther("b.openAnyway").open();
      return answer == Window.OK ? dialog.getSelectedRow() : answer == QuestionDialog.OTHER ? OPEN_ANYWAY : QUIT;
   }

   // The newer settings are kept as another copy.
   private void useCopy(File copy) {
      try {
         // Read before, because it can be the oldest one, which is removed when there are too many.
         byte[] settings = readCopy(copy);
         this.copies.makeVersionCopy(this.getFileVersion());
         this.write(output -> output.write(settings));

         for (String name : this.preferenceNames()) {
            this.setToDefault(name);
         }

         this.load();
      } catch (IOException | IllegalArgumentException exception) {
         // They are opened as they are.
         exception.printStackTrace();
         this.setProblem(Problem.NOT_COPIED, this.copies.getBackupFolder());
      }
   }

   // Fails if it is damaged.
   private static byte[] readCopy(File copy) throws IOException {
      byte[] settings = Files.readAllBytes(copy.toPath());
      new Properties().load(new ByteArrayInputStream(settings));
      return settings;
   }

   // Sancho has to open again to use them, and nothing else is saved until then.
   void restore(File copy) throws IOException {
      try {
         byte[] settings = readCopy(copy);
         this.makeManualCopy();
         this.write(output -> output.write(settings));
         this.saveAllowed = false;
      } catch (IllegalArgumentException exception) {
         throw new IOException(exception);
      }
   }

   File getCopyFolder() {
      return this.copies.getFolder(this.getString(FOLDER));
   }

   List<SettingsCopies.Copy> getCopies() {
      return this.copies.getCopies(this.getString(FOLDER));
   }

   SettingsCopies.Copy makeManualCopy() throws IOException {
      this.save();
      return this.copies.makeCopy(SettingsCopies.Kind.MANUAL, this.getFileVersion(), this.getCopyFolder());
   }

   // Only if something has changed since the last one. The settings have to be saved before, and this can be in another thread.
   synchronized void makeScheduledCopy() throws IOException {
      // If not, the file is not of this Sancho.
      if (this.saveAllowed) {
         SettingsCopies.Copy last = SettingsCopies.getLast(this.getCopies(), SettingsCopies.Kind.SCHEDULED);
         if (last == null || !this.copies.hasSameSettings(last)) {
            this.copies.makeCopy(SettingsCopies.Kind.SCHEDULED, this.getFileVersion(), this.getCopyFolder());
         }

         SettingsCopies.removeOldScheduled(this.getCopies(), this::getCopyCount);
      }
   }

   // The last one is always kept.
   int getCopyCount(SettingsCopies.Rule rule) {
      return Math.max(rule == SettingsCopies.Rule.LAST ? 1 : 0, this.getInt(rule.preference));
   }

   private String getFileVersion() {
      String version = this.getString(VERSION).replaceAll("[^A-Za-z0-9.-]", "_");
      return version.isEmpty() ? SettingsCopies.NO_VERSION : version;
   }

   static boolean isPasswordName(String name) {
      return PASSWORD_NAMES.matcher(name).matches();
   }

   private boolean isPassword(String name) {
      return isPasswordName(name) && !this.getString(name).isEmpty();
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
         this.setProblem(Problem.NO_PASSWORDS, this.copies.makeVersionCopy("passwords"));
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
         this.setProblem(Problem.DAMAGED, this.copies.makeVersionCopy("damaged"));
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
            this.copies.makeVersionCopy(this.getFileVersion());
         }

         // Saved now, before anything of the old version is changed, so that the copy is made only once.
         this.setValue(VERSION, version);
         this.save();
      } catch (IOException exception) {
         exception.printStackTrace();
         if (!this.getString(VERSION).equals(version)) {
            this.setValue(VERSION, version);
            this.setProblem(Problem.NOT_COPIED, this.copies.getBackupFolder());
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
            SettingsCopies.copyPermissions(target, temporary);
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
}
