package sancho.view.transfer;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import sancho.model.mldonkey.Client;
import sancho.view.friends.clientDirectories.ClientDirectoriesTableView;
import sancho.view.friends.clientDirectories.ClientDirectoriesViewFrame;
import sancho.view.friends.clientFiles.ClientFilesTableMenuListener;
import sancho.view.friends.clientFiles.ClientFilesTableView;
import sancho.view.friends.clientFiles.ClientFilesViewFrame;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DetailDialog;
import sancho.view.utility.dialogs.DialogIcon;

/** The files that a client shares, by folders. */
public class ClientFilesDialog extends DetailDialog {
   private static final int DOWNLOAD_ID = IDialogConstants.CLIENT_ID;
   private final Client client;
   private ClientFilesTableView filesView;

   public ClientFilesDialog(Shell shell, Client client) {
      super(shell, SResources.getString("l.clientFiles"), 820, true);
      this.client = client;
      this.setHeader(DialogIcon.CLIENT, ClientDetailDialog.getName(client), SResources.getString("dlg.clientFiles.header"));
   }

   protected Button createHeaderButton(Composite header) {
      return AbstractDetailDialog.createFriendButton(header, this.client);
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      String sashName = "clientFilesSash";
      SashForm sashForm = WidgetFactory.createSashForm(createTableArea(composite, 260), sashName);
      ClientDirectoriesViewFrame directoriesFrame = new ClientDirectoriesViewFrame(sashForm, "l.clientDirectories", "tab.friends.buttonSmall", null);
      ClientFilesViewFrame filesFrame = new ClientFilesViewFrame(sashForm, "l.clientFiles", "tab.friends.buttonSmall", null);
      ClientDirectoriesTableView directoriesView = (ClientDirectoriesTableView)directoriesFrame.getGView();
      this.filesView = (ClientFilesTableView)filesFrame.getGView();
      directoriesView.setFilesView(this.filesView);
      directoriesView.setInput(this.client);
      // Another folder also changes the selected files: there are none.
      directoriesView.getViewer().addSelectionChangedListener(event -> this.updateDownloadButton());
      this.filesView.getViewer().addSelectionChangedListener(event -> this.updateDownloadButton());
      WidgetFactory.loadSashForm(sashForm, sashName);
      return composite;
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, DOWNLOAD_ID, SResources.getString("b.download"), false);
      super.createButtonsForButtonBar(parent);
      this.updateDownloadButton();
   }

   private void updateDownloadButton() {
      this.getButton(DOWNLOAD_ID).setEnabled(!this.getSelection().isEmpty());
   }

   private IStructuredSelection getSelection() {
      return (IStructuredSelection)this.filesView.getViewer().getSelection();
   }

   protected void buttonPressed(int buttonId) {
      if (buttonId == DOWNLOAD_ID) {
         ((ClientFilesTableMenuListener)this.filesView.getMenuListener()).downloadSelected();
      } else {
         super.buttonPressed(buttonId);
      }
   }
}
