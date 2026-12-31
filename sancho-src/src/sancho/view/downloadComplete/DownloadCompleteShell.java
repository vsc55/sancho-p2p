package sancho.view.downloadComplete;

import java.io.File;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import sancho.utility.VersionInfo;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.ConfirmDialog;
import sancho.view.utility.dialogs.DetailDialog;
import sancho.view.utility.dialogs.DialogIcon;

/** The history of the finished downloads. */
public class DownloadCompleteShell extends DetailDialog {
   private DownloadCompleteTableView tableView;
   private Button deleteButton;

   public DownloadCompleteShell(Shell shell) {
      super(shell, SResources.getString("menu.tools.downloadHistory"), 820, true);
      this.setHeader(DialogIcon.CLOCK, SResources.getString("menu.tools.downloadHistory"), "");
      this.rememberBounds("downloadHistoryWindowBounds");
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      DownloadCompleteViewFrame viewFrame = new DownloadCompleteViewFrame(
         createTableArea(composite, 300), "l.downloadCompleteTitle", "tab.transfers.buttonSmall", null
      );
      this.tableView = (DownloadCompleteTableView)viewFrame.getGView();
      return composite;
   }

   protected void createButtonBarStart(Composite row) {
      this.deleteButton = this.createStartButton(row, "dlg.history.delete", this::deleteHistory);
      this.updateCount();
   }

   private void updateCount() {
      int count = this.tableView.getHistoryCount();
      this.setSubheading(format("dlg.history.count", String.valueOf(count)));
      this.deleteButton.setEnabled(count > 0);
   }

   private void deleteHistory() {
      ConfirmDialog dialog = new ConfirmDialog(
         this.getShell(), DialogIcon.DELETE, SResources.getString("dlg.history.question"), SResources.getString("dlg.history.consequence"), "b.delete"
      );
      if (dialog.ask()) {
         File logFile = new File(VersionInfo.getDownloadLogFile());
         if (logFile.delete() || !logFile.exists()) {
            this.tableView.clear();
            this.updateCount();
            this.getButton(IDialogConstants.CANCEL_ID).setFocus();
         } else {
            this.setSubheading(format("dlg.history.notDeleted", logFile.getPath()));
         }
      }
   }
}
