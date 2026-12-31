package sancho.view.utility.dialogs;

import gnu.trove.TLongIntHashMap;
import java.util.Arrays;
import java.util.Date;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.core.ICore;
import sancho.core.Sancho;
import sancho.view.MainWindow;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.SResources;

public class DebugDialog extends DetailDialog {
   private Text text;

   public DebugDialog(Shell shell) {
      super(shell, SResources.getString("menu.tools.debug"), 640, true);
      this.setHeader(DialogIcon.BUG, SResources.getString("dlg.debug.heading"), SResources.getString("dlg.debug.info"));
      Runtime.getRuntime().gc();
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.OK_ID, SResources.getString("mi.copy"), false);
      super.createButtonsForButtonBar(parent);
   }

   // Copies, and the window stays open.
   protected void okPressed() {
      MainWindow.copyToClipboard(this.text.getText());
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      this.text = createTextArea(composite, this.getReport(), 240);
      return composite;
   }

   private String getReport() {
      StringBuilder buffer = new StringBuilder();
      String newline = "\n";
      buffer.append(System.getProperty("java.vm.name") + " " + System.getProperty("java.vm.version") + newline);
      buffer.append("Config: " + PreferenceLoader.getPrefFile() + newline);
      buffer.append(
         "Connect: "
            + Sancho.getCoreFactory().getNumRetries()
            + ": "
            + Sancho.getCoreFactory().getUptime()
            + " "
            + Sancho.getCoreFactory().getConnectedString()
            + newline
      );
      if (Sancho.hasCollectionFactory()) {
         ICore core = Sancho.getCore();
         buffer.append("Core Protocol: " + core.getProtocol() + newline);
         buffer.append("Network Collection: " + core.getNetworkCollection().size() + newline);
         buffer.append("File Collection: " + core.getFileCollection().size() + newline);
         buffer.append("SharedFile Collection: " + core.getSharedFileCollection().size() + newline);
         buffer.append("Client Collection: " + core.getClientCollection().size() + newline);
         buffer.append("Server Collection: " + core.getServerCollection().size() + newline);
         buffer.append("User Collection: " + core.getUserCollection().size() + newline);
         buffer.append("Room Collection: " + core.getRoomCollection().size() + newline);
         buffer.append("Result Collection: " + core.getResultCollection().getNumResults() + " " + core.getResultCollection().getStats() + newline);
         buffer.append("Uploaders Collection: " + core.getClientCollection().getUploadersWeakMap().size() + newline);
         buffer.append("Pending Collection: " + core.getClientCollection().getPendingWeakMap().size() + newline);
         buffer.append("Friends Collection: " + core.getClientCollection().getFriendsWeakMap().size() + newline);
         appendCleanMap(buffer, core.getClientCollection().getHistoryMap(), "Clean clients: ", newline);
         appendCleanMap(buffer, core.getServerCollection().getHistoryMap(), "Clean servers: ", newline);
         buffer.append(core.getLastMessage());
      }

      return buffer.toString();
   }

   private static void appendCleanMap(StringBuilder buffer, TLongIntHashMap map, String label, String newline) {
      long[] keys = map.keys();
      Arrays.sort(keys);

      for (int i = 0; i < keys.length; i++) {
         Date date = new Date(keys[i]);
         buffer.append(label + map.get(keys[i]) + " @ " + date.toString() + newline);
      }
   }
}
