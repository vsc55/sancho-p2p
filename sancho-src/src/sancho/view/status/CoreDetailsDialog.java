package sancho.view.status;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.core.Sancho;
import sancho.model.mldonkey.ConsoleMessage;
import sancho.utility.MyObservable;
import sancho.utility.MyObserver;
import sancho.view.MainWindow;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DetailDialog;
import sancho.view.utility.dialogs.DialogIcon;

/**
 * The answer of the console command "sysinfo". The core looks at all its disks to write it, and waits for one that does
 * not answer, so it is only asked for with this window.
 */
public class CoreDetailsDialog extends DetailDialog implements MyObserver {
   private static final String COMMAND = "sysinfo";
   private static final Pattern ANSWER = Pattern.compile("Eval command: " + COMMAND + "\\s*\\n(.*)", Pattern.DOTALL);
   private ConsoleMessage consoleMessage;
   private Text text;
   private Button copyButton;
   private boolean waiting;

   public CoreDetailsDialog(Shell shell) {
      super(shell, SResources.getString("status.details"), 760, true);
      this.setHeader(DialogIcon.SERVER, SResources.getString("status.details"), SResources.getString("status.details.info"));
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      this.text = createTextArea(composite, "", 380);
      this.text.addListener(SWT.Dispose, event -> this.stopWaiting());
      return composite;
   }

   protected void createButtonBarStart(Composite row) {
      this.copyButton = this.createStartButton(row, "mi.copy", () -> MainWindow.copyToClipboard(this.text.getText()));
      this.createStartButton(row, "mi.refresh", this::request);
      this.request();
   }

   private void request() {
      this.stopWaiting();
      this.copyButton.setEnabled(false);
      if (Sancho.hasCollectionFactory()) {
         this.text.setText(SResources.getString("status.details.waiting"));
         this.waiting = true;
         this.consoleMessage = Sancho.getCore().getConsoleMessage();
         this.consoleMessage.addObserver(this);
         Sancho.send((short)29, COMMAND);
      } else {
         this.text.setText(SResources.getString("l.disconnected"));
      }
   }

   private void stopWaiting() {
      this.waiting = false;
      if (this.consoleMessage != null) {
         this.consoleMessage.deleteObserver(this);
         this.consoleMessage = null;
      }
   }

   public void update(MyObservable observable, Object value, int flags) {
      Matcher matcher = ANSWER.matcher((String)value);
      if (matcher.find() && !this.text.isDisposed()) {
         String answer = matcher.group(1).replaceFirst("^[\\r\\n]+", "").stripTrailing();
         this.text.getDisplay().asyncExec(() -> this.show(answer));
      }
   }

   private void show(String answer) {
      if (!this.text.isDisposed() && this.waiting) {
         this.stopWaiting();
         this.text.setText(answer.replaceAll("\\r?\\n", Text.DELIMITER));
         this.copyButton.setEnabled(true);
      }
   }
}
