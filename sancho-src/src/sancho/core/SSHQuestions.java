package sancho.core;

import com.jcraft.jsch.UserInfo;
import java.util.function.BooleanSupplier;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import sancho.view.utility.SResources;
import sancho.view.utility.Splash;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.dialogs.NoticeDialog;
import sancho.view.utility.dialogs.QuestionDialog;
import sancho.view.utility.dialogs.TextDialog;
import sancho.view.utility.setupWizard.HostObject;

/** Asks the user what JSch needs to know while it opens a tunnel. JSch calls it from the thread of the connection. */
final class SSHQuestions implements UserInfo {
   private final Display display;
   private final Shell shell;
   private final BooleanSupplier wanted;
   private final String address;
   private String password;

   // The shell is the window that opens the tunnel, or null when Sancho connects. Nothing is asked if the tunnel is no
   // longer wanted.
   SSHQuestions(Display display, Shell shell, BooleanSupplier wanted, HostObject host) {
      this.display = display;
      this.shell = shell;
      this.wanted = wanted;
      this.address = host.ssh_host + ":" + host.ssh_port;
   }

   private void show(Runnable window) {
      this.display.syncExec(() -> {
         if (!this.wanted.getAsBoolean()) {
            return;
         }

         if (this.shell == null) {
            Splash.setVisible(false);
         }

         window.run();
         if (this.shell == null) {
            Splash.setVisible(true);
         }
      });
   }

   public String getPassphrase() {
      return this.password;
   }

   public String getPassword() {
      return this.password;
   }

   private boolean askForPassword(String message) {
      SSHMessage translated = SSHMessage.translate(message, "dlg.password.ssh");
      String[] entered = new String[1];
      this.show(
         () -> entered[0] = new TextDialog(this.shell, DialogIcon.KEY, translated.getHeading(), translated.getText(), "hm.password", "", "b.logIn")
            .asSecret()
            .ask()
      );
      if (entered[0] == null) {
         return false;
      }

      this.password = entered[0];
      return true;
   }

   public boolean promptPassphrase(String message) {
      return this.askForPassword(message);
   }

   public boolean promptPassword(String message) {
      return this.askForPassword(message);
   }

   public boolean promptYesNo(String message) {
      SSHMessage translated = SSHMessage.translate(message, "dlg.ssh.question");
      boolean[] accepted = new boolean[1];
      this.show(() -> {
         HeaderDialog.Tone tone = translated.isDangerous() ? HeaderDialog.Tone.DANGER : HeaderDialog.Tone.WARNING;
         accepted[0] = new QuestionDialog(this.shell, tone, DialogIcon.SHIELD, translated.getHeading(), this.address, SResources.getString("b.yes"))
            .withText(translated.getText())
            .withCancel("b.no")
            .ask();
      });
      return accepted[0];
   }

   public void showMessage(String message) {
      SSHMessage translated = SSHMessage.translate(message, "dlg.ssh.message");
      this.show(() -> NoticeDialog.open(this.shell, DialogIcon.INFO, translated.getHeading(), this.address, translated.getText()));
   }
}
