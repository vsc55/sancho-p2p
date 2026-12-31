package sancho.view.shares;

import org.eclipse.swt.custom.CLabel;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import sancho.core.ICore;
import sancho.model.mldonkey.Client;
import sancho.model.mldonkey.enums.EnumNetwork;
import sancho.model.mldonkey.SharedFile;
import sancho.model.mldonkey.SharedFileCollection;
import sancho.utility.ObjectMap;
import sancho.view.MainWindow;
import sancho.view.transfer.AbstractDetailDialog;
import sancho.view.transfer.fileDialog.SubfilesViewFrame;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;

/**
 * The details of a shared file, in tabs: what is known of it, who is downloading it and, if it has several files inside,
 * such as a torrent, the list of them.
 */
public class SharedFileDetailDialog extends AbstractDetailDialog {
   private static final int TABLE_HEIGHT = 200;
   private static final int REFRESH_MILLISECONDS = 5000;
   private static final int COPIED_MILLISECONDS = 2000;
   private final SharedFile sharedFile;
   private final ICore core;
   private final SharedFileCollection sharedFiles;
   private final ObjectMap allUploaders;
   private final ObjectMap uploaders = new ObjectMap(false);
   private CLabel clSize;
   private CLabel clUploaded;
   private CLabel clRequests;
   private CLabel clUploaders;
   private CLabel clFormat;
   private CTabItem uploadersTab;

   protected SharedFileDetailDialog(Shell shell, SharedFile sharedFile) {
      super(shell, SResources.getString("dlg.sharedFile.title"), 720, true);
      this.sharedFile = sharedFile;
      this.core = sharedFile.getCore();
      this.sharedFiles = this.core.getSharedFileCollection();
      this.allUploaders = this.core.getClientCollection().getUploadersWeakMap();
      this.setHeader(DialogIcon.SHARE, sharedFile.getName(), format("dlg.network", sharedFile.getNetworkName()));
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      CTabFolder tabFolder = createTabFolder(composite);
      this.createInformation(createPage(tabFolder, DialogIcon.INFO, SResources.getString("l.general")));
      Composite uploadersPage = createPage(tabFolder, DialogIcon.USERS, "");
      this.uploadersTab = tabFolder.getItem(1);
      if (this.hasRepeatedName()) {
         this.createWrappedLabel(uploadersPage, SResources.getString("dlg.sharedFile.sameName"), 60, 1);
      }

      new FileUploadersViewFrame(createTableArea(uploadersPage, TABLE_HEIGHT), this.uploaders);
      String[] subFileNames = this.sharedFile.getSubFileNames();
      if (subFileNames != null) {
         Composite page = createPage(tabFolder, DialogIcon.FOLDER, SResources.getString("l.subFiles") + " (" + subFileNames.length + ")");
         new SubfilesViewFrame(createTableArea(page, TABLE_HEIGHT), "l.subFiles", "up_arrow_blue", null, this.sharedFile);
      }

      tabFolder.setSelection(0);
      this.updateLabels();
      // A shared file does not say that it has changed: its collection does.
      this.sharedFiles.addObserver(this);
      this.allUploaders.addObserver(this);
      this.requestChanges();
      return composite;
   }

   private void createInformation(Composite page) {
      Composite facts = createFacts(page, 4);
      this.clSize = this.createFact(facts, getLabelText("dd.f.size"), 1);
      this.clUploaded = this.createFact(facts, getLabelText("dd.c.uploaded"), 1);
      this.clRequests = this.createFact(facts, getLabelText("upload.requests"), 1);
      this.clUploaders = this.createFact(facts, getLabelText("dlg.sharedFile.uploaders"), 1);
      String[] hashes = this.sharedFile.getUIDs();
      Composite panel = this.createFilePanel(
         page, this.sharedFile.getEnumNetwork(), hashes == null ? new String[]{this.sharedFile.getMD4().toUpperCase()} : hashes
      );
      this.clFormat = this.createFact(panel, getLabelText("dd.f.magic"), 2);
   }

   protected void createButtonBarStart(Composite row) {
      if (this.hasED2K()) {
         Composite buttons = new Composite(row, SWT.NONE);
         buttons.setLayout(WidgetFactory.createGridLayout(1, MARGIN, 0, 0, 0, false));
         Button copyButton = new Button(buttons, SWT.PUSH);
         copyButton.setText(SResources.getString("dlg.sharedFile.copyLink"));
         this.setButtonLayoutData(copyButton);
         copyButton.addListener(SWT.Selection, event -> this.copyLink(copyButton));
      }
   }

   private boolean hasED2K() {
      String[] uids = this.sharedFile.getUIDs();
      if (uids == null) {
         return this.sharedFile.getEnumNetwork() == EnumNetwork.DONKEY;
      }

      for (String uid : uids) {
         if (uid.startsWith("urn:ed2k:")) {
            return true;
         }
      }

      return false;
   }

   private void copyLink(Button copyButton) {
      MainWindow.copyToClipboard(this.sharedFile.getED2K());
      copyButton.setText(SResources.getString("dlg.sharedFile.linkCopied"));
      copyButton.getDisplay().timerExec(COPIED_MILLISECONDS, () -> {
         if (!copyButton.isDisposed()) {
            copyButton.setText(SResources.getString("dlg.sharedFile.copyLink"));
         }
      });
   }

   // The core sends neither the clients nor the counters of the file until it is asked.
   private void requestChanges() {
      if (this.core.isConnected()) {
         this.core.send((short)49);
         if (this.core.getProtocol() >= 23) {
            this.core.send((short)57);
         }
      }

      Shell shell = this.getShell();
      shell.getDisplay().timerExec(REFRESH_MILLISECONDS, () -> {
         if (!shell.isDisposed()) {
            this.requestChanges();
         }
      });
   }

   public void updateLabels() {
      this.updateUploaders();
      setFact(this.clSize, this.sharedFile.getSizeString());
      setFact(this.clUploaded, this.sharedFile.getUploadedString());
      setFact(this.clRequests, this.sharedFile.getRequestsString());
      setFact(this.clUploaders, String.valueOf(this.uploaders.size()));
      setFact(this.clFormat, this.sharedFile.getMagic());
      this.uploadersTab.setText(SResources.getString("dlg.sharedFile.uploaders") + " (" + this.uploaders.size() + ")");
   }

   private void updateUploaders() {
      for (Object uploader : this.allUploaders.getKeyArray()) {
         if (this.isDownloading((Client)uploader)) {
            this.uploaders.addOrUpdate(uploader);
         } else {
            this.uploaders.remove(uploader);
         }
      }

      for (Object uploader : this.uploaders.getKeyArray()) {
         if (!this.allUploaders.contains(uploader)) {
            this.uploaders.remove(uploader);
         }
      }
   }

   // The core does not say which file each client downloads, only its name.
   private boolean isDownloading(Client client) {
      return client.isUploader()
         && client.getEnumNetwork() == this.sharedFile.getEnumNetwork()
         && client.getUploadFilename().equals(this.sharedFile.getName());
   }

   private boolean hasRepeatedName() {
      for (Object value : this.sharedFiles.getValues()) {
         SharedFile other = (SharedFile)value;
         if (other != this.sharedFile && other.getEnumNetwork() == this.sharedFile.getEnumNetwork() && other.getName().equals(this.sharedFile.getName())) {
            return true;
         }
      }

      return false;
   }

   public boolean close() {
      this.sharedFiles.deleteObserver(this);
      this.allUploaders.deleteObserver(this);
      return super.close();
   }
}
