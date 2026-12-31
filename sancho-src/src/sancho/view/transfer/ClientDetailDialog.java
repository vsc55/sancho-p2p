package sancho.view.transfer;

import org.eclipse.swt.custom.CLabel;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import sancho.model.mldonkey.Client;
import sancho.model.mldonkey.File;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;

/** The details of a client and, if it is a source of a download, the parts of the file that each one has. */
public class ClientDetailDialog extends AbstractDetailDialog {
   private final File file;
   private final Client client;
   private CLabel clRating;
   private CLabel clActivity;
   private CLabel clKind;
   private CLabel clSockAddr;
   private CLabel clUploaded;
   private CLabel clDownloaded;
   private CLabel clHash;
   private CLabel clPort;
   private CLabel clHasFiles;
   private CLabel clsui;

   public ClientDetailDialog(Shell shell, File file, Client client) {
      super(shell, SResources.getString("dlg.client.title"), 700, false);
      this.file = file;
      this.client = client;
      this.setHeader(DialogIcon.CLIENT, getName(client), this.getProgramText());
   }

   // A window without this text would have no header.
   static String getName(Client client) {
      String name = client.getNameOrAddress();
      return name.isEmpty() ? SResources.getString("l.client") + " " + client.getId() : name;
   }

   private String getProgramText() {
      String network = this.client.getEnumNetwork().getName();
      String software = this.client.getSoftware();
      return software.isEmpty() ? format("dlg.network", network) : format("dlg.client.header", software, network);
   }

   protected Button createHeaderButton(Composite header) {
      return createFriendButton(header, this.client);
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      Composite facts = createFacts(composite, 3);
      this.clActivity = this.createFact(facts, getLabelText("dd.c.activity"), 1);
      this.clUploaded = this.createFact(facts, getLabelText("dd.c.uploaded"), 1);
      this.clDownloaded = this.createFact(facts, getLabelText("dd.c.downloaded"), 1);
      this.clRating = this.createFact(facts, getLabelText("dd.c.rating"), 1);
      this.clHasFiles = this.createFact(facts, getLabelText("dd.c.hasFiles"), 1);
      this.clsui = this.createFact(facts, getLabelText("dd.c.identification"), 1);
      if (this.file != null) {
         this.createChunkBar(composite, SResources.getString("dd.c.localChunks"), null, this.file, null);
         this.createChunkBar(composite, SResources.getString("dd.c.clientChunks"), this.client, this.file, null);
      }

      Composite panel = this.createPanel(composite, DialogIcon.LINK, SResources.getString("dlg.client.connection"));
      this.clSockAddr = this.createFact(panel, getLabelText("dd.c.address"), 1);
      this.clPort = this.createFact(panel, getLabelText("dd.c.port"), 1);
      this.clKind = this.createFact(panel, getLabelText("dd.c.kind"), 1);
      this.clHash = this.createFact(panel, getLabelText("dd.c.hash"), 1);
      this.updateLabels();
      if (this.file != null) {
         this.file.addObserver(this);
      }

      this.client.addObserver(this);
      return composite;
   }

   public void updateLabels() {
      this.setHeading(getName(this.client));
      this.setSubheading(this.getProgramText());
      setFact(this.clRating, String.valueOf(this.client.getRating()));
      setFact(this.clActivity, this.client.getClientActivity());
      setFact(this.clKind, this.client.getModeString());
      setFact(this.clSockAddr, this.client.getAddr().toString());
      setFact(this.clPort, String.valueOf(this.client.getPort()));
      setFact(this.clHash, this.client.getHash());
      setFact(this.clUploaded, this.client.getUploadedString());
      setFact(this.clDownloaded, this.client.getDownloadedString());
      setFact(this.clHasFiles, SResources.getString(this.client.hasFiles() ? "b.yes" : "b.no"));
      String key;
      switch (this.client.getSUI()) {
         case 0:
            key = "dd.c.identification.invalid";
            break;
         case 1:
            key = "dd.c.identification.successful";
            break;
         default:
            key = "dd.c.identification.none";
      }

      setFact(this.clsui, SResources.getString(key));
   }

   public boolean close() {
      this.client.deleteObserver(this);
      if (this.file != null) {
         this.file.deleteObserver(this);
      }

      return super.close();
   }
}
