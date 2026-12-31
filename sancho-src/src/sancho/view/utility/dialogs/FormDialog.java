package sancho.view.utility.dialogs;

import java.util.function.Function;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.DirectoryDialog;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import org.eclipse.swt.widgets.Text;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;

/**
 * Base of the windows with fields to fill in. The button that accepts is only enabled when the fields are right, and a
 * line below them says what is wrong.
 */
public abstract class FormDialog extends HeaderDialog {
   protected static final int WIDTH_IN_CHARS = 60;
   private Canvas problemIcon;
   private Canvas successIcon;
   private Label messageLabel;

   protected FormDialog(Shell shell, String title) {
      super(shell, title);
   }

   protected abstract void createFields(Composite composite);

   // The text of the problem, which can be empty, or null if everything is right.
   protected abstract String validate();

   // What can be done, but has a consequence that is easy to miss.
   protected String getWarning() {
      return "";
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      this.createFields(composite);
      this.createMessage(composite);
      return composite;
   }

   // The line for the problems, in the two columns of the content.
   protected void createMessage(Composite composite) {
      Composite message = new Composite(composite, SWT.NONE);
      message.setLayout(WidgetFactory.createGridLayout(3, 0, 0, 6, 0, false));
      message.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, false, 2, 1));
      this.problemIcon = DialogIcon.WARNING.createCanvas(message, 16, Tone.DANGER.getColor(composite.getBackground()));
      this.successIcon = DialogIcon.CHECK.createCanvas(message, 16, Tone.NORMAL.getColor(composite.getBackground()));
      this.messageLabel = new Label(message, SWT.WRAP);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.widthHint = this.convertWidthInCharsToPixels(WIDTH_IN_CHARS);
      gridData.heightHint = Math.max(16, this.convertHeightInCharsToPixels(1));
      this.messageLabel.setLayoutData(gridData);
      this.showMessage("");
   }

   protected void createButtonsForButtonBar(Composite parent) {
      super.createButtonsForButtonBar(parent);
      // An empty window is not wrong yet: only disable the button, without a complaint.
      this.updateAcceptButton();
   }

   protected String updateAcceptButton() {
      String problem = this.validate();
      this.getButton(IDialogConstants.OK_ID).setEnabled(problem == null);
      return problem;
   }

   protected void changed() {
      if (this.getButton(IDialogConstants.OK_ID) != null) {
         String problem = this.updateAcceptButton();
         this.showProblem(problem == null ? this.getWarning() : problem);
      }
   }

   protected void showMessage(String text) {
      this.showText(text, null);
   }

   protected void showProblem(String text) {
      this.showText(text, text.isEmpty() ? null : Tone.DANGER);
   }

   protected void showSuccess(String text) {
      this.showText(text, Tone.NORMAL);
   }

   // Without a tone, it is only information.
   private void showText(String text, Tone tone) {
      setIconShown(this.problemIcon, tone == Tone.DANGER);
      setIconShown(this.successIcon, tone == Tone.NORMAL);
      this.messageLabel.setForeground(tone == null ? null : tone.getColor(this.messageLabel.getBackground()));
      this.messageLabel.setText(escape(text));
      this.messageLabel.getParent().layout();
      this.growForMessage();
   }

   private static void setIconShown(Canvas icon, boolean shown) {
      icon.setVisible(shown);
      ((GridData)icon.getLayoutData()).exclude = !shown;
   }

   // There is always one line for the message. A longer one makes the window taller, and it stays so.
   private void growForMessage() {
      int width = this.messageLabel.getSize().x;
      GridData gridData = (GridData)this.messageLabel.getLayoutData();
      int missing = width == 0 ? 0 : this.messageLabel.computeSize(width, SWT.DEFAULT).y - gridData.heightHint;
      if (missing > 0) {
         gridData.heightHint += missing;
         Shell shell = this.getShell();
         shell.setSize(shell.getSize().x, shell.getSize().y + missing);
         shell.layout(true, true);
      }
   }

   protected Text createText(Composite composite, String labelKey, String value, int style) {
      this.createLabel(composite, labelKey);
      return this.createField(composite, value, style);
   }

   // Without a label.
   protected Text createField(Composite composite, String value, int style) {
      Text text = new Text(composite, SWT.BORDER | style);
      text.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      text.setText(value);
      text.addModifyListener(event -> this.changed());
      return text;
   }

   // A folder of this computer.
   protected Text createFolderText(Composite composite, String labelKey, String value) {
      return this.createPathText(composite, labelKey, value, () -> new DirectoryDialog(this.getShell()).open());
   }

   // The chooser returns null if it is cancelled.
   protected Text createPathText(Composite composite, String labelKey, String value, Supplier<String> chooser) {
      this.createLabel(composite, labelKey);
      Composite row = this.createRow(composite, 2);
      Text text = this.createField(row, value, SWT.NONE);
      ((GridData)text.getLayoutData()).widthHint = this.convertWidthInCharsToPixels(45);
      Button button = new Button(row, SWT.PUSH);
      button.setText(SResources.getString("b.browse"));
      button.addListener(SWT.Selection, event -> {
         String path = chooser.get();
         if (path != null) {
            text.setText(path);
         }
      });
      return text;
   }

   protected Spinner createSpinner(Composite composite, int minimum, int maximum, int value) {
      return this.createSpinner(composite, minimum, maximum, value, this::changed);
   }

   protected Spinner createScale(Composite composite, int minimum, int maximum, int scaleMinimum, int scaleMaximum, int value) {
      return this.createScale(composite, minimum, maximum, scaleMinimum, scaleMaximum, value, this::changed);
   }

   // Waits for an address, and does not complain while its start is being typed.
   public static boolean isHttps(String address) {
      return address.toLowerCase(Locale.ROOT).startsWith("https:");
   }

   public static Function<String, String> startsWith(String... starts) {
      return text -> {
         String lower = text.toLowerCase(Locale.ROOT);
         if (Stream.of(starts).anyMatch(start -> start.startsWith(lower))) {
            return "";
         } else {
            return Stream.of(starts).anyMatch(lower::startsWith) && text.chars().noneMatch(Character::isWhitespace)
               ? null
               : format("dlg.address.invalid", String.join(", ", starts));
         }
      };
   }
}
