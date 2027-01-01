package sancho.view.viewFrame;

import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.swt.widgets.Composite;
import sancho.view.viewer.GView;
import sancho.view.viewer.actions.ColumnSelectorAction;

/** A table of the main window inside another window: with its title, the box to filter and the menu of the columns. */
public abstract class DialogTableViewFrame extends ViewFrame {
   protected DialogTableViewFrame(Composite composite, String title, String imageString) {
      super(composite, title, imageString, null);
   }

   protected void showTable(GView gView) {
      this.gView = gView;
      this.createViewListener(new ColumnsViewListener(this));
      this.createViewToolBar();
      // The table of a window has no tab that activates it, and only an active one shows the changes.
      this.setActive(true);
      this.setVisible(true);
   }

   public void createViewToolBar() {
      super.createViewToolBar();
      this.addRefine();
   }

   private static class ColumnsViewListener extends ViewListener {
      ColumnsViewListener(ViewFrame viewFrame) {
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
