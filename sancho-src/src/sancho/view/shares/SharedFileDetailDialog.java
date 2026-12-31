package sancho.view.shares;

import org.eclipse.swt.custom.CLabel;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import sancho.model.mldonkey.SharedFile;
import sancho.model.mldonkey.SharedFileCollection;
import sancho.view.transfer.AbstractDetailDialog;
import sancho.view.transfer.fileDialog.SubfilesViewFrame;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;

/** The details of a shared file and, if it has several files inside, such as a torrent, the list of them. */
public class SharedFileDetailDialog extends AbstractDetailDialog {
   private final SharedFile sharedFile;
   private final SharedFileCollection sharedFiles;
   private CLabel clSize;
   private CLabel clUploaded;
   private CLabel clRequests;
   private CLabel clFormat;

   protected SharedFileDetailDialog(Shell shell, SharedFile sharedFile) {
      super(shell, SResources.getString("dlg.sharedFile.title"), 620, sharedFile.getSubFileNames() != null);
      this.sharedFile = sharedFile;
      this.sharedFiles = sharedFile.getCore().getSharedFileCollection();
      String network = sharedFile.getNetworkName();
      String[] subFileNames = sharedFile.getSubFileNames();
      this.setHeader(
         DialogIcon.SHARE,
         sharedFile.getName(),
         subFileNames == null ? format("dlg.network", network) : format("dlg.sharedFile.header", network, String.valueOf(subFileNames.length))
      );
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      Composite facts = createFacts(composite, 3);
      this.clSize = this.createFact(facts, getLabelText("dd.f.size"), 1);
      this.clUploaded = this.createFact(facts, getLabelText("dd.c.uploaded"), 1);
      this.clRequests = this.createFact(facts, getLabelText("upload.requests"), 1);
      String[] hashes = this.sharedFile.getUIDs();
      Composite panel = this.createFilePanel(composite, hashes == null ? new String[]{this.sharedFile.getMD4().toUpperCase()} : hashes);
      this.clFormat = this.createFact(panel, getLabelText("dd.f.magic"), 2);
      if (this.sharedFile.getSubFileNames() != null) {
         new SubfilesViewFrame(createTableArea(composite, 220), "l.subFiles", "up_arrow_blue", null, this.sharedFile);
      }

      this.updateLabels();
      // A shared file does not say that it has changed: its collection does.
      this.sharedFiles.addObserver(this);
      return composite;
   }

   public void updateLabels() {
      setFact(this.clSize, this.sharedFile.getSizeString());
      setFact(this.clUploaded, this.sharedFile.getUploadedString());
      setFact(this.clRequests, this.sharedFile.getRequestsString());
      setFact(this.clFormat, this.sharedFile.getMagic());
   }

   public boolean close() {
      this.sharedFiles.deleteObserver(this);
      return super.close();
   }
}
