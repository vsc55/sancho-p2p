package sancho.view.server;

import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import sancho.core.Sancho;
import sancho.utility.HttpsDownload;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.AbstractTab;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.TextDialog;
import sancho.view.utility.SResources;
import sancho.view.viewFrame.TabbedSashViewFrame;

public class ServerViewFrame extends TabbedSashViewFrame {
   public ServerViewFrame(SashForm sashForm, String prefString, String labelText, AbstractTab tab) {
      super(sashForm, prefString, labelText, tab, "server");
      this.gView = new ServerTableView(this);
      this.createViewListener(new ServerViewListener(this));
      this.createViewToolBar();
      this.switchToTab(this.cTabFolder.getItems()[0]);
   }

   public void createViewToolBar() {
      super.createViewToolBar();
      this.addToolItem("ti.s.cleanOld", "minus", new SelectionAdapter() {
         public void widgetSelected(SelectionEvent event) {
            if (Sancho.hasCollectionFactory()) {
               ServerViewFrame.this.getCore().getServerCollection().cleanOldServers();
            }
         }
      });
      this.addToolItem("ti.s.addServer", "plus", new SelectionAdapter() {
         public void widgetSelected(SelectionEvent event) {
            if (Sancho.hasCollectionFactory()) {
               AddServerDialog dialog = new AddServerDialog(
                  ServerViewFrame.this.gView.getShell(), ServerViewFrame.this.getCore().getNetworkCollection().getNetworks()
               );
               if (dialog.open() == 0 && Sancho.hasCollectionFactory()) {
                  ServerViewFrame.this.getCore().getServerCollection().addServer(dialog.getNetwork(), dialog.getAddress(), (short)dialog.getPort());
               }
            }
         }
      });
      this.addToolItem("ti.s.addServerMet", "plus-globe", new SelectionAdapter() {
         public void widgetSelected(SelectionEvent event) {
            String text = new TextDialog(
                  ServerViewFrame.this.gView.getShell(),
                  DialogIcon.SERVER,
                  SResources.getString("ti.s.addServerMet"),
                  SResources.getString("dlg.met.header"),
                  "dlg.address",
                  PreferenceLoader.loadString("serverMetURL"),
                  "b.add"
               )
               .withValidator(TextDialog.startsWith("http://", "https://"))
               .withWarning(address -> TextDialog.isHttps(address) ? SResources.getString("dlg.met.https") : "")
               .ask();
            if (text != null && Sancho.hasCollectionFactory()) {
               PreferenceLoader.getPreferenceStore().setValue("serverMetURL", text);
               PreferenceLoader.saveStore();
               if (TextDialog.isHttps(text)) {
                  HttpsDownload.addServers(text);
               } else {
                  ServerViewFrame.this.getCore().getServerCollection().addServerList(text);
               }
            }
         }
      });
      this.addToolSeparator();
      this.addRefine();
   }
}
