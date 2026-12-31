package sancho.view.shares;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import sancho.core.Sancho;
import sancho.model.mldonkey.IPreview;
import sancho.model.mldonkey.Network;
import sancho.model.mldonkey.Option;
import sancho.model.mldonkey.SharedFile;
import sancho.model.mldonkey.enums.EnumNetwork;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.FormDialog;
import sancho.view.utility.NoDuplicatesCombo;
import sancho.view.utility.SResources;
import sancho.view.viewer.table.GTableMenuListenerClient;
import sancho.view.viewer.table.GTableView;

public class UploadTableMenuListener extends GTableMenuListenerClient {
   // $VF: synthetic field
   static Class class$sancho$model$mldonkey$SharedFile;

   public UploadTableMenuListener(GTableView view) {
      super(view);
   }

   protected void onDeleteKey() {
   }

   public void selectionChanged(SelectionChangedEvent event) {
      this.collectSelections(
         event,
         class$sancho$model$mldonkey$SharedFile == null
            ? (class$sancho$model$mldonkey$SharedFile = class$("sancho.model.mldonkey.SharedFile"))
            : class$sancho$model$mldonkey$SharedFile
      );
   }

   protected void sendToStatusline(String text) {
      if (text != null) {
         this.gView.getViewFrame().getATab().getMainWindow().getStatusline().setText(text);
      }
   }

   public void menuAboutToShow(IMenuManager menu) {
      if (this.selectedObjects.size() > 0) {
         SharedFile sharedFile = (SharedFile)this.selectedObjects.get(0);
         if (sharedFile.getSubFileNames() != null) {
            menu.add(new SharedFileDetailAction());
         }

         if (Sancho.hasCollectionFactory() && Sancho.getCore().getProtocol() >= 34) {
            Network network = Sancho.getCore().getNetworkCollection().getByEnum(EnumNetwork.BT);
            if (network != null) {
               menu.add(new ComputeTorrentAction());
            }
         }

         IPreview[] previews = new IPreview[this.selectedObjects.size()];
         int[] ids = new int[this.selectedObjects.size()];

         for (int i = 0; i < this.selectedObjects.size(); i++) {
            previews[i] = (IPreview)this.selectedObjects.get(i);
            ids[i] = -1;
         }

         this.addPreview(menu, previews, ids);
         this.addClipboardMenu(menu);
         this.addWebServicesMenu(menu, sharedFile.getMD4(), sharedFile.getED2K(), sharedFile.getSize());
         this.addSelectAllMenu(menu);
      }
   }

   // $VF: synthetic method
   static Class class$(String name) {
      try {
         return Class.forName(name);
      } catch (ClassNotFoundException exception) {
         throw new NoClassDefFoundError(exception.getMessage());
      }
   }

   // JFace Action: shows the detail dialog for the first selected shared file
   private class SharedFileDetailAction extends Action {
      public SharedFileDetailAction() {
         super(SResources.getString("m.d.fileDetails"));
         this.setImageDescriptor(SResources.getImageDescriptor("info"));
      }

      public void run() {
         SharedFile sharedFile = (SharedFile)selectedObjects.get(0);
         if (sharedFile != null) {
            new SharedFileDetailDialog(gView.getShell(), sharedFile).open();
         }
      }
   }

   // JFace Action: prompts for tracker/comment and computes a torrent per selected shared file
   private class ComputeTorrentAction extends Action {
      public ComputeTorrentAction() {
         super(SResources.getString("l.computeTorrent"));
         this.setImageDescriptor(EnumNetwork.BT.getImageDescriptor());
      }

      public void run() {
         for (int i = 0; i < selectedObjects.size(); i++) {
            SharedFile sharedFile = (SharedFile)selectedObjects.get(i);
            ComputeTorrentDialog dialog = new ComputeTorrentDialog(gView.getShell(), sharedFile.getName());
            if (dialog.open() == 0) {
               sharedFile.computeTorrent(dialog.getTracker(), dialog.getComment());
            }
         }
      }
   }

   // Dialog: collects tracker and comment values used when computing a torrent
   private static class ComputeTorrentDialog extends FormDialog {
      private String tracker;
      private String comment;
      private NoDuplicatesCombo trackerCombo;
      private NoDuplicatesCombo commentCombo;

      public ComputeTorrentDialog(Shell shell, String fileName) {
         super(shell, SResources.getString("dlg.torrent.heading"));
         this.setHeader(DialogIcon.TORRENT, SResources.getString("dlg.torrent.heading"), fileName);
      }

      protected String getAcceptText() {
         return SResources.getString("b.create");
      }

      // It starts with the value that the core has for new torrents.
      private NoDuplicatesCombo createCombo(Composite composite, String labelKey, String name) {
         this.createLabel(composite, labelKey);
         NoDuplicatesCombo combo = new NoDuplicatesCombo(composite, SWT.BORDER);
         if (PreferenceLoader.loadBoolean("searchSaveEntries")) {
            combo.setItems(PreferenceLoader.loadStringArray(name + ".sArray"));
         }

         GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
         gridData.widthHint = this.convertWidthInCharsToPixels(45);
         combo.setLayoutData(gridData);
         if (Sancho.hasCollectionFactory()) {
            Option option = (Option)Sancho.getCore().getCollectionFactory().getOptionCollection().get("BT-default_" + name);
            if (option != null) {
               combo.setText(option.getValue());
            }
         }

         return combo;
      }

      protected void createFields(Composite composite) {
         this.trackerCombo = this.createCombo(composite, "l.tracker", "tracker");
         this.commentCombo = this.createCombo(composite, "l.comment", "comment");
      }

      protected String validate() {
         return null;
      }

      protected void okPressed() {
         this.tracker = this.saveEntry(this.trackerCombo, "tracker.sArray");
         this.comment = this.saveEntry(this.commentCombo, "comment.sArray");
         super.okPressed();
      }

      private String saveEntry(NoDuplicatesCombo combo, String preference) {
         String text = combo.getText();
         combo.add(text, 0);
         if (PreferenceLoader.loadBoolean("searchSaveEntries")) {
            PreferenceLoader.setValue(preference, combo.getItems(), 25);
         } else {
            PreferenceLoader.getPreferenceStore().setValue(preference, "");
         }

         return text;
      }

      public String getTracker() {
         return this.tracker;
      }

      public String getComment() {
         return this.comment;
      }
   }
}
