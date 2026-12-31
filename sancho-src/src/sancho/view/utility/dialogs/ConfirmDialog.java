package sancho.view.utility.dialogs;

import org.eclipse.swt.widgets.Shell;
import sancho.view.utility.SResources;

/** Asks before something that can't be undone. The Enter key does not accept it. */
public class ConfirmDialog extends QuestionDialog {
   public ConfirmDialog(Shell shell, DialogIcon icon, String question, String subheading, String acceptKey) {
      super(shell, Tone.DANGER, icon, question, subheading, SResources.getString(acceptKey));
   }
}
