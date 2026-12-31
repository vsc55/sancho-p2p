package sancho.view.viewer.actions;

import java.io.File;
import org.eclipse.jface.action.Action;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.model.mldonkey.IPreview;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.FormDialog;
import sancho.view.utility.SResources;
import sancho.view.utility.TransferDialog;

public class TransferAction extends Action {
   IPreview[] iPreviewArray;
   int[] subFiles;
   Shell shell;

   public TransferAction(Shell shell, IPreview[] previews, int[] subFiles) {
      super(SResources.getString("td.menuText"));
      this.setImageDescriptor(SResources.getImageDescriptor("down_arrow_green"));
      this.shell = shell;
      this.iPreviewArray = previews;
      this.subFiles = subFiles;
   }

   public void run() {
      DestinationDialog dialog = new DestinationDialog(this.shell, this.iPreviewArray);
      if (dialog.open() == 0) {
         String directory = dialog.getDirectory();

         for (int i = 0; i < this.iPreviewArray.length; i++) {
            TransferDialog transferDialog = new TransferDialog(this.shell, this.iPreviewArray[i], this.subFiles, directory);
            transferDialog.open();
         }
      }
   }

   // Dialog that prompts for the destination directory before starting downloads.
   private static class DestinationDialog extends FormDialog {
      private String directory;
      private Text text;

      DestinationDialog(Shell shell, IPreview[] previews) {
         super(shell, SResources.getString("td.title"));
         String description = previews.length == 1 ? previews[0].getName() : format("ac.fileOwner.count", String.valueOf(previews.length));
         this.setHeader(DialogIcon.FOLDER, SResources.getString("dlg.fetch.heading"), description);
      }

      protected String getAcceptText() {
         return SResources.getString("b.fetch");
      }

      protected void createFields(Composite composite) {
         this.text = this.createFolderText(composite, "dlg.fetch.folder", PreferenceLoader.loadString("previewDownloadDirectory"));
      }

      protected String validate() {
         String folder = this.text.getText();
         if (folder.isEmpty()) {
            return "";
         } else {
            return new File(folder).isDirectory() ? null : SResources.getString("dlg.folder.notFound");
         }
      }

      protected void okPressed() {
         this.directory = this.text.getText();
         super.okPressed();
      }

      String getDirectory() {
         return this.directory;
      }
   }
}
