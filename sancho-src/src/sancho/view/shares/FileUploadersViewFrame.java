package sancho.view.shares;

import org.eclipse.swt.widgets.Composite;
import sancho.utility.ObjectMap;
import sancho.view.transfer.uploaders.UploadersTableView;
import sancho.view.viewFrame.DialogTableViewFrame;
import sancho.view.viewFrame.ViewFrame;

/** The clients that are downloading one shared file, in a table like the uploads one of the Transfers tab. */
class FileUploadersViewFrame extends DialogTableViewFrame {
   FileUploadersViewFrame(Composite composite, ObjectMap uploaders) {
      super(composite, "l.uploaders", "up_arrow_blue");
      this.showTable(new FileUploadersTableView(this, uploaders));
   }

   private static class FileUploadersTableView extends UploadersTableView {
      FileUploadersTableView(ViewFrame viewFrame, ObjectMap uploaders) {
         super(viewFrame, "fileUploaders", uploaders);
      }
   }
}
