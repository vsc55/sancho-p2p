package sancho.view.shares;

import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import sancho.model.mldonkey.SharedFile;
import sancho.view.transfer.fileDialog.SubfilesViewFrame;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DetailDialog;
import sancho.view.utility.dialogs.DialogIcon;

/** The files inside a shared one, such as a torrent. */
public class SharedFileDetailDialog extends DetailDialog {
   private final SharedFile sharedFile;

   protected SharedFileDetailDialog(Shell shell, SharedFile sharedFile) {
      super(shell, SResources.getString("dlg.sharedFile.title"), 620, true);
      this.sharedFile = sharedFile;
      this.setHeader(DialogIcon.SHARE, sharedFile.getName(), format("dlg.sharedFile.header", String.valueOf(sharedFile.getSubFileNames().length)));
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      new SubfilesViewFrame(createTableArea(composite, 220), "l.subFiles", "up_arrow_blue", null, this.sharedFile);
      return composite;
   }
}
