package sancho.view.utility.dialogs;

import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import sancho.view.utility.SResources;

/** Asks before something that can't be undone. The question and its consequence are in the header. */
public class ConfirmDialog extends HeaderDialog {
   private final String acceptKey;

   public ConfirmDialog(Shell shell, DialogIcon icon, String question, String consequence, String acceptKey) {
      super(shell, "Sancho");
      this.acceptKey = acceptKey;
      this.setTone(Tone.DANGER);
      this.setHeader(icon, question, consequence);
   }

   public boolean ask() {
      return this.open() == OK;
   }

   protected String getAcceptText() {
      return SResources.getString(this.acceptKey);
   }

   // There is nothing between the header and the buttons.
   protected Control createDialogArea(Composite parent) {
      this.createHeader(parent);
      return parent;
   }
}
