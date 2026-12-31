package sancho.view.utility.dialogs;

import java.util.function.Function;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.view.utility.SResources;

/** Asks for one text. */
public class TextDialog extends FormDialog {
   private final String labelKey;
   private final String acceptKey;
   private String value;
   private String example = "";
   private boolean secret;
   private Function<String, String> validator = text -> text.isEmpty() ? "" : null;
   private Function<String, String> warning = text -> "";
   private Text text;

   public TextDialog(Shell shell, DialogIcon icon, String heading, String subheading, String labelKey, String value, String acceptKey) {
      super(shell, heading);
      this.setHeader(icon, heading, subheading);
      this.labelKey = labelKey;
      this.value = value;
      this.acceptKey = acceptKey;
   }

   // Shown in gray while the field is empty.
   public TextDialog withExample(String example) {
      this.example = example;
      return this;
   }

   // For a password, which can be empty.
   public TextDialog asSecret() {
      this.secret = true;
      this.validator = text -> null;
      return this;
   }

   // It returns the problem, which can be an empty text, or null if there is none.
   public TextDialog withValidator(Function<String, String> validator) {
      this.validator = validator;
      return this;
   }

   // It returns a consequence of what is written, or an empty text.
   public TextDialog withWarning(Function<String, String> warning) {
      this.warning = warning;
      return this;
   }

   // Opens the window. Null if it is cancelled.
   public String ask() {
      return this.open() == OK ? this.value : null;
   }

   protected String getAcceptText() {
      return SResources.getString(this.acceptKey);
   }

   protected void createFields(Composite composite) {
      this.text = this.createText(composite, this.labelKey, this.value, this.secret ? SWT.PASSWORD : SWT.NONE);
      this.text.setMessage(this.example);
      if (!this.secret) {
         ((GridData)this.text.getLayoutData()).widthHint = this.convertWidthInCharsToPixels(WIDTH_IN_CHARS);
      }

      this.text.selectAll();
   }

   private String getText() {
      return this.secret ? this.text.getText() : this.text.getText().trim();
   }

   protected String validate() {
      return this.validator.apply(this.getText());
   }

   protected String getWarning() {
      return this.warning.apply(this.getText());
   }

   protected void okPressed() {
      this.value = this.getText();
      super.okPressed();
   }
}
