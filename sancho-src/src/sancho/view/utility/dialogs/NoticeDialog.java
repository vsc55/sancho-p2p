package sancho.view.utility.dialogs;

import org.eclipse.swt.widgets.Shell;
import sancho.view.utility.SResources;

/** Tells something that needs no answer. */
public class NoticeDialog extends QuestionDialog {
   private NoticeDialog(Shell shell, Tone tone, DialogIcon icon, String heading, String subheading, String text) {
      super(shell, tone, icon, heading, subheading, SResources.getString("b.close"));
      this.withText(text).withCancel(null);
   }

   public static void open(Shell shell, DialogIcon icon, String heading, String subheading, String text) {
      new NoticeDialog(shell, Tone.NORMAL, icon, heading, subheading, text).open();
   }

   // For something that did not work.
   public static void openProblem(Shell shell, String heading, String subheading, String text) {
      new NoticeDialog(shell, Tone.WARNING, DialogIcon.EXCLAMATION, heading, subheading, text).open();
   }
}
