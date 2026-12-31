package sancho.view.utility.dialogs;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.core.ICore;
import sancho.core.Sancho;
import sancho.utility.VersionInfo;
import sancho.view.MainWindow;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.SResources;
import sancho.view.utility.WebLauncher;

/** An unexpected error. The report is public, so Sancho adds no names, folders or addresses to the error. */
public class BugDialog extends DetailDialog {
   private final String trace;
   private Text text;

   public BugDialog(Shell shell, String trace) {
      super(shell, SResources.getString("dlg.bug.title"), 640, true);
      this.trace = trace;
      this.setTone(Tone.DANGER);
      this.setHeader(DialogIcon.BUG, SResources.getString("dlg.bug.heading"), SResources.getString("dlg.bug.info"));
   }

   protected Control createContents(Composite parent) {
      Control contents = super.createContents(parent);
      // It opens by itself: the Enter key of someone who is typing must neither close it nor open the browser.
      this.text.setFocus();
      return contents;
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.OK_ID, SResources.getString("b.copyAndReport"), true);
      this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString("b.close"), false);
   }

   protected void okPressed() {
      MainWindow.copyToClipboard(this.text.getText());
      WebLauncher.openLink(VersionInfo.getBugPage() + "/new?template=bug_report.yml");
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      this.createWrappedLabel(composite, SResources.getString("dlg.bug.text"), 60, 1);
      this.text = createTextArea(composite, this.getReport(), 240);
      return composite;
   }

   private String getReport() {
      return VersionInfo.getName()
         + " "
         + VersionInfo.getVersion()
         + VersionInfo.getBrand()
         + "\n"
         + System.getProperty("os.name")
         + " "
         + System.getProperty("os.version")
         + " "
         + System.getProperty("java.vm.specification.vendor")
         + " "
         + System.getProperty("java.version")
         + "\nswt-"
         + VersionInfo.getSWTPlatform()
         + "-"
         + SWT.getVersion()
         + " "
         + Sancho.getUptime()
         + "\n"
         + Runtime.getRuntime().freeMemory()
         + "/"
         + Runtime.getRuntime().totalMemory()
         + "\n"
         + getCoreInfo()
         + "\nCG:"
         + toInt(PreferenceLoader.loadBoolean("displayChunkGraphs"))
         + "|CE:"
         + toInt(!PreferenceLoader.loadString("coreExecutable").equals(""))
         + "|KC:"
         + toInt(PreferenceLoader.loadBoolean("killCoreOnExit"))
         + "|\n\n"
         + this.trace;
   }

   private static String getCoreInfo() {
      ICore core = Sancho.getCore();
      String info = core == null
         ? "No Core"
         : core.getProtocol()
            + "|"
            + core.getFileCollection().size()
            + "|"
            + core.getClientCollection().size()
            + "|"
            + core.getUserCollection().size()
            + "|"
            + core.getRoomCollection().size()
            + "|"
            + core.getResultCollection().size()
            + "|"
            + core.getResultCollection().getNumResults();
      return info + "\nCF:" + Sancho.getCoreFactory().getNumRetries() + ":" + Sancho.getCoreFactory().getUptime();
   }

   private static int toInt(boolean value) {
      return value ? 1 : 0;
   }
}
