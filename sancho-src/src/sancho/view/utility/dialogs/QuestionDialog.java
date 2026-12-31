package sancho.view.utility.dialogs;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import sancho.view.utility.SResources;

/**
 * Asks what to do. The question is in the header, and it can have an explanation, a list of names and a check. The
 * buttons say what they do. It can have one more answer, OTHER, between the usual ones.
 */
public class QuestionDialog extends HeaderDialog {
   public static final int OTHER = IDialogConstants.CLIENT_ID + 1;
   private static final int TEXT_WIDTH = 62;
   private static final int VISIBLE_NAMES = 8;
   private final String acceptText;
   private final List<String> names = new ArrayList<>();
   private String text = "";
   private String checkKey;
   private boolean checked;
   private String otherKey;
   private String cancelKey = "b.goBack";

   public QuestionDialog(Shell shell, Tone tone, DialogIcon icon, String heading, String subheading, String acceptText) {
      super(shell, "Sancho");
      this.acceptText = acceptText;
      this.setTone(tone);
      this.setHeader(icon, heading, subheading);
   }

   public QuestionDialog withText(String explanation) {
      this.text = explanation == null ? "" : explanation.trim();
      return this;
   }

   public QuestionDialog withNames(List<String> shownNames) {
      this.names.addAll(shownNames);
      return this;
   }

   public QuestionDialog withCheck(String labelKey) {
      this.checkKey = labelKey;
      return this;
   }

   public QuestionDialog withOther(String labelKey) {
      this.otherKey = labelKey;
      return this;
   }

   // Null for a window with nothing to refuse.
   public QuestionDialog withCancel(String labelKey) {
      this.cancelKey = labelKey;
      return this;
   }

   // The other windows can be used while this one is open.
   public QuestionDialog withoutModality() {
      this.setShellStyle(this.getShellStyle() & ~SWT.APPLICATION_MODAL);
      return this;
   }

   public boolean ask() {
      return this.open() == OK;
   }

   public boolean isChecked() {
      return this.checked;
   }

   protected String getAcceptText() {
      return this.acceptText;
   }

   protected Control createDialogArea(Composite parent) {
      if (this.text.isEmpty() && this.names.isEmpty() && this.checkKey == null) {
         this.createHeader(parent);
         return parent;
      }

      Composite composite = (Composite)super.createDialogArea(parent);
      if (!this.text.isEmpty()) {
         this.createWrappedLabel(composite, this.text, TEXT_WIDTH, 2);
      }

      if (!this.names.isEmpty()) {
         org.eclipse.swt.widgets.List list = new org.eclipse.swt.widgets.List(composite, SWT.BORDER | SWT.V_SCROLL | SWT.H_SCROLL);
         list.setItems(this.names.toArray(new String[0]));
         GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true, 2, 1);
         gridData.widthHint = this.convertWidthInCharsToPixels(TEXT_WIDTH);
         gridData.heightHint = Math.min(VISIBLE_NAMES, this.names.size()) * list.getItemHeight();
         list.setLayoutData(gridData);
      }

      if (this.checkKey != null) {
         Button check = new Button(composite, SWT.CHECK);
         check.setText(SResources.getString(this.checkKey));
         check.setLayoutData(new GridData(SWT.BEGINNING, SWT.CENTER, false, false, 2, 1));
         check.addListener(SWT.Selection, event -> this.checked = check.getSelection());
      }

      return composite;
   }

   protected void createButtonsForButtonBar(Composite parent) {
      boolean danger = this.getTone() == Tone.DANGER;
      this.createButton(parent, IDialogConstants.OK_ID, escape(this.getAcceptText()), !danger);
      if (this.otherKey != null) {
         this.createButton(parent, OTHER, SResources.getString(this.otherKey), false);
      }

      if (this.cancelKey != null) {
         this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString(this.cancelKey), danger);
      }
   }

   protected void buttonPressed(int buttonId) {
      if (buttonId == OTHER) {
         this.setReturnCode(OTHER);
         this.close();
      } else {
         super.buttonPressed(buttonId);
      }
   }
}
