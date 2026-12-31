package sancho.view.utility.dialogs;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import org.eclipse.swt.widgets.Text;
import sancho.view.utility.SResources;

/** Asks for a host and a port. */
public class HostDialog extends FormDialog {
   private static final int MAX_PORT = 65535;
   private final int defaultPort;
   private Text hostText;
   private Spinner portSpinner;
   private String host;
   private int port;

   public HostDialog(Shell shell, DialogIcon icon, String heading, int defaultPort) {
      super(shell, heading);
      this.defaultPort = defaultPort;
      this.setHeader(icon, heading, SResources.getString("dlg.host.header"));
   }

   public String getHost() {
      return this.host;
   }

   public int getPort() {
      return this.port;
   }

   protected String getAcceptText() {
      return SResources.getString("b.add");
   }

   protected void createFields(Composite composite) {
      this.hostText = this.createText(composite, "hm.host", "", SWT.NONE);
      this.hostText.setMessage(SResources.getString("dlg.host.example"));
      this.createLabel(composite, "hm.port");
      this.portSpinner = this.createSpinner(composite, 1, MAX_PORT, this.defaultPort);
   }

   protected String getHostText() {
      return this.hostText.getText().trim();
   }

   protected String validate() {
      String text = this.getHostText();
      if (text.isEmpty()) {
         return "";
      } else {
         return text.chars().anyMatch(Character::isWhitespace) ? SResources.getString("l.invalidInput") : null;
      }
   }

   protected void okPressed() {
      this.host = this.getHostText();
      this.port = this.portSpinner.getSelection();
      super.okPressed();
   }
}
