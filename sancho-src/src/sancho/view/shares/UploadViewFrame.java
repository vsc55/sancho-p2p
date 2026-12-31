package sancho.view.shares;

import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.widgets.Composite;
import sancho.core.Sancho;
import sancho.view.utility.AbstractTab;
import sancho.view.viewFrame.TabbedViewFrame;

public class UploadViewFrame extends TabbedViewFrame {
   public UploadViewFrame(Composite parent, String name, String text, AbstractTab tab) {
      super(parent, name, text, tab, "uploads");
      this.gView = new UploadTableView(this);
      this.createViewListener(new UploadViewListener(this));
      this.createViewToolBar();
      this.switchToTab(this.cTabFolder.getItems()[0]);
   }

   public void createViewToolBar() {
      super.createViewToolBar();
      this.addToolItem("ti.u.unshare", "minus", new SelectionAdapter() {
         public void widgetSelected(SelectionEvent event) {
            new ShareFolderDialog(UploadViewFrame.this.gView.getShell(), false).open();
         }
      });
      this.addToolItem("ti.u.share", "plus", new SelectionAdapter() {
         public void widgetSelected(SelectionEvent event) {
            new ShareFolderDialog(UploadViewFrame.this.gView.getShell(), true).open();
         }
      });
      this.addToolItem("ti.u.reshare", "rotate", new SelectionAdapter() {
         public void widgetSelected(SelectionEvent event) {
            if (Sancho.hasCollectionFactory()) {
               UploadViewFrame.this.getCore().getSharedFileCollection().reshare();
            }
         }
      });
      this.addToolSeparator();
      this.addRefine();
   }
}
