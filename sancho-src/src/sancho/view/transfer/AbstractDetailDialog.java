package sancho.view.transfer;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import sancho.model.mldonkey.Client;
import sancho.model.mldonkey.File;
import sancho.model.mldonkey.Network;
import sancho.model.mldonkey.enums.EnumClientType;
import sancho.utility.MyObservable;
import sancho.utility.MyObserver;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DetailDialog;

/** Base of the windows with the details of a download or a client, which change while the window is open. */
public abstract class AbstractDetailDialog extends DetailDialog implements MyObserver {
   protected AbstractDetailDialog(Shell shell, String title, int width, boolean resizable) {
      super(shell, title, width, resizable);
   }

   protected Label createChunkBar(Composite composite, String title, Client client, File file, Network network) {
      Label label = this.createTitle(composite, title);
      ChunkCanvas chunkCanvas = new ChunkCanvas(composite, SWT.NO_BACKGROUND, client, file, network, false);
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.heightHint = 18;
      chunkCanvas.setLayoutData(gridData);
      return label;
   }

   protected static Button createFriendButton(Composite header, Client client) {
      Button button = new Button(header, SWT.PUSH);
      if (client.getEnumClientType() == EnumClientType.FRIEND) {
         showAsFriend(button);
      } else {
         button.setText(SResources.getString("dd.c.addFriend"));
      }

      button.addListener(SWT.Selection, event -> {
         client.addAsFriend();
         showAsFriend(button);
      });
      return button;
   }

   private static void showAsFriend(Button button) {
      button.setText(SResources.getString("dlg.client.friend"));
      button.setEnabled(false);
      button.requestLayout();
   }

   public abstract void updateLabels();

   public void updateViews() {
   }

   public void update(MyObservable observable, Object arg, int id) {
      Shell shell = this.getShell();
      if (shell != null && !shell.isDisposed()) {
         shell.getDisplay().asyncExec(() -> {
            if (!shell.isDisposed()) {
               this.updateLabels();
               this.updateViews();
            }
         });
      }
   }
}
