package sancho.view.shares;

import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.swt.widgets.Composite;
import sancho.utility.ObjectMap;
import sancho.view.transfer.uploaders.UploadersTableView;
import sancho.view.viewer.actions.ColumnSelectorAction;
import sancho.view.viewFrame.ViewFrame;
import sancho.view.viewFrame.ViewListener;

/** The clients that are downloading one shared file, in a table like the uploads one of the Transfers tab. */
class FileUploadersViewFrame extends ViewFrame {
   FileUploadersViewFrame(Composite composite, ObjectMap uploaders) {
      super(composite, "l.uploaders", "up_arrow_blue", null);
      this.gView = new FileUploadersTableView(this, uploaders);
      this.createViewListener(new FileUploadersViewListener(this));
      this.createViewToolBar();
      // The table of a window has no tab that activates it, and only an active one shows the changes.
      this.setActive(true);
      this.setVisible(true);
   }

   public void createViewToolBar() {
      super.createViewToolBar();
      this.addRefine();
   }

   private static class FileUploadersTableView extends UploadersTableView {
      FileUploadersTableView(ViewFrame viewFrame, ObjectMap uploaders) {
         super(viewFrame, "fileUploaders", uploaders);
      }
   }

   private static class FileUploadersViewListener extends ViewListener {
      FileUploadersViewListener(ViewFrame viewFrame) {
         super(viewFrame);
      }

      public void menuAboutToShow(IMenuManager menuManager) {
         menuManager.add(new ColumnSelectorAction(this.gView));
         menuManager.add(new Separator());
         this.createDynamicColumnSubMenu(menuManager);
         this.createSortByColumnSubMenu(menuManager);
      }
   }
}
