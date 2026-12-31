package sancho.view.shares;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.dnd.DND;
import org.eclipse.swt.dnd.DropTarget;
import org.eclipse.swt.dnd.DropTargetAdapter;
import org.eclipse.swt.dnd.DropTargetEvent;
import org.eclipse.swt.dnd.FileTransfer;
import org.eclipse.swt.dnd.TextTransfer;
import org.eclipse.swt.dnd.Transfer;
import org.eclipse.swt.dnd.TransferData;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import org.eclipse.swt.widgets.Text;
import sancho.core.Sancho;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.FormDialog;

/** Shares a folder of the core, or stops sharing it. It can stay open for the next one, and folders can be dropped on it. */
class ShareFolderDialog extends FormDialog {
   private static final int MORE_ID = IDialogConstants.CLIENT_ID;
   private static final int MAX_PRIORITY = 999;
   private static final String[] STRATEGIES = {"only_directory", "directories", "all_files", "mp3s", "avis", "incoming_files", "incoming_directories"};
   private final boolean share;
   private Text folderText;
   private Spinner prioritySpinner;
   private Combo strategyCombo;

   ShareFolderDialog(Shell shell, boolean share) {
      super(shell, SResources.getString(share ? "dlg.share.heading" : "dlg.unshare.heading"));
      this.share = share;
      this.setHeader(
         DialogIcon.SHARE,
         SResources.getString(share ? "dlg.share.heading" : "dlg.unshare.heading"),
         SResources.getString(share ? "dlg.share.header" : "dlg.unshare.header")
      );
   }

   protected String getAcceptText() {
      return SResources.getString(this.share ? "b.share" : "b.unshare");
   }

   protected void createFields(Composite composite) {
      this.folderText = this.createFolderText(composite, "dlg.folder", "");
      this.activateDropTarget(this.folderText);
      if (this.share) {
         this.createLabel(composite, "m.d.priority");
         this.prioritySpinner = this.createSpinner(composite, 0, MAX_PRIORITY, 0);
         this.createLabel(composite, "dlg.share.strategy");
         this.strategyCombo = new Combo(composite, SWT.READ_ONLY);
         this.strategyCombo.setItems(STRATEGIES);
         this.strategyCombo.select(0);
      }
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.OK_ID, this.getAcceptText(), true);
      this.createButton(parent, MORE_ID, SResources.getString(this.share ? "b.shareMore" : "b.unshareMore"), false);
      this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString("b.close"), false);
      this.updateAcceptButton();
   }

   protected String validate() {
      return this.folderText.getText().trim().isEmpty() ? "" : null;
   }

   protected String updateAcceptButton() {
      String problem = super.updateAcceptButton();
      this.getButton(MORE_ID).setEnabled(problem == null);
      return problem;
   }

   protected void okPressed() {
      this.send(this.folderText.getText().trim());
      super.okPressed();
   }

   protected void buttonPressed(int buttonId) {
      if (buttonId == MORE_ID) {
         this.send(this.folderText.getText().trim());
      } else {
         super.buttonPressed(buttonId);
      }
   }

   private void send(String folder) {
      if (Sancho.hasCollectionFactory()) {
         String command = this.share
            ? "share " + this.prioritySpinner.getSelection() + " \"" + folder + "\" " + this.strategyCombo.getText()
            : "unshare \"" + folder + "\"";
         Sancho.send((short)29, command);
         this.folderText.setText("");
         this.folderText.setFocus();
         this.showMessage(format("dlg.share.sent", folder));
      }
   }

   private void activateDropTarget(final Text text) {
      DropTarget dropTarget = new DropTarget(text, DND.DROP_DEFAULT | DND.DROP_COPY | DND.DROP_LINK);
      final TextTransfer textTransfer = TextTransfer.getInstance();
      final FileTransfer fileTransfer = FileTransfer.getInstance();
      dropTarget.setTransfer(new Transfer[]{fileTransfer, textTransfer});
      dropTarget.addDropListener(new DropTargetAdapter() {
         public void dragEnter(DropTargetEvent event) {
            if (event.detail == DND.DROP_DEFAULT) {
               event.detail = (event.operations & DND.DROP_COPY) != 0 ? DND.DROP_COPY : DND.DROP_NONE;
            }

            for (TransferData dataType : event.dataTypes) {
               if (fileTransfer.isSupportedType(dataType)) {
                  event.currentDataType = dataType;
                  if (event.detail != DND.DROP_COPY) {
                     event.detail = DND.DROP_NONE;
                  }
                  break;
               }
            }
         }

         // Several folders are sent at once, and one is left in the field to choose how to share it.
         public void drop(DropTargetEvent event) {
            if (textTransfer.isSupportedType(event.currentDataType)) {
               text.append((String)event.data);
            } else if (fileTransfer.isSupportedType(event.currentDataType)) {
               String[] files = (String[])event.data;
               if (files.length == 1) {
                  text.setText(files[0]);
               } else {
                  for (String file : files) {
                     ShareFolderDialog.this.send(file);
                  }
               }
            }
         }
      });
   }
}
