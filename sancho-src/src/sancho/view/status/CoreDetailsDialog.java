package sancho.view.status;

import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.core.Sancho;
import sancho.view.MainWindow;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DetailDialog;
import sancho.view.utility.dialogs.DialogIcon;

/**
 * The answer of the console command "sysinfo". The core looks at all its disks to write it, and waits for one that does
 * not answer, so it is only asked for with this window.
 */
public class CoreDetailsDialog extends DetailDialog {
   private static final String COMMAND = "sysinfo";
   private Text text;
   private Button copyButton;
   private int lastRequest;

   public CoreDetailsDialog(Shell shell) {
      super(shell, SResources.getString("status.details"), 760, true);
      this.setHeader(DialogIcon.SERVER, SResources.getString("status.details"), SResources.getString("status.details.info"));
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      this.text = createTextArea(composite, "", 380);
      return composite;
   }

   protected void createButtonBarStart(Composite row) {
      this.copyButton = this.createStartButton(row, "mi.copy", () -> MainWindow.copyToClipboard(this.text.getText()));
      this.createStartButton(row, "mi.refresh", this::request);
      this.request();
   }

   private void request() {
      this.copyButton.setEnabled(false);
      this.lastRequest++;
      if (Sancho.hasCollectionFactory()) {
         int request = this.lastRequest;
         this.text.setText(SResources.getString("status.details.waiting"));
         Sancho.getCore().getConsoleMessage().ask(COMMAND, answer -> {
            if (!this.text.isDisposed()) {
               this.text.getDisplay().asyncExec(() -> this.show(answer, request));
            }
         });
      } else {
         this.text.setText(SResources.getString("l.disconnected"));
      }
   }

   private void show(String answer, int request) {
      if (!this.text.isDisposed() && request == this.lastRequest) {
         this.text.setText(answer.replaceFirst("^[\\r\\n]+", "").stripTrailing().replaceAll("\\r?\\n", Text.DELIMITER));
         this.copyButton.setEnabled(true);
      }
   }
}
