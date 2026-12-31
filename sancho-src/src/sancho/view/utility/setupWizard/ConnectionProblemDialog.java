package sancho.view.utility.setupWizard;

import java.util.function.LongSupplier;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import sancho.core.Sancho;
import sancho.utility.SwissArmy;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.QuestionDialog;

/** Sancho could not connect to the core. The answers are to try again (OK), to change the connection (OTHER) or to leave. */
public class ConnectionProblemDialog extends QuestionDialog {
   private static final int COUNTDOWN_DELAY = 500;
   private LongSupplier lockSeconds;

   // The output of a core that Sancho started is in another window, which has to work.
   public ConnectionProblemDialog(DialogIcon icon, String heading, String subheading, String text) {
      super(null, Tone.WARNING, icon, heading, subheading, SResources.getString("b.retry"));
      this.withText(text).withOther("b.changeConnection").withCancel(Sancho.hasLoaded() ? "b.close" : "b.quit").withoutModality();
   }

   // The core refuses any login until these seconds pass.
   public static ConnectionProblemDialog forLock(LongSupplier lockSeconds) {
      ConnectionProblemDialog dialog = new ConnectionProblemDialog(
         DialogIcon.LOCK, getLockHeading(lockSeconds.getAsLong()), SResources.getString("dlg.locked.info"), SResources.getString("dlg.locked.text")
      );
      dialog.lockSeconds = lockSeconds;
      return dialog;
   }

   private static String getLockHeading(long seconds) {
      return seconds > 0L ? format("dlg.locked.heading", SwissArmy.calcTimeOfSeconds(seconds)) : SResources.getString("dlg.locked.over");
   }

   protected void createButtonsForButtonBar(Composite parent) {
      super.createButtonsForButtonBar(parent);
      if (this.lockSeconds != null) {
         this.updateCountdown();
      }
   }

   private void updateCountdown() {
      Shell shell = this.getShell();
      if (shell == null || shell.isDisposed()) {
         return;
      }

      long seconds = this.lockSeconds.getAsLong();
      this.setHeading(getLockHeading(seconds));
      Button retryButton = this.getButton(IDialogConstants.OK_ID);
      retryButton.setEnabled(seconds <= 0L);
      if (seconds > 0L) {
         shell.getDisplay().timerExec(COUNTDOWN_DELAY, this::updateCountdown);
      } else {
         retryButton.setFocus();
      }
   }
}
