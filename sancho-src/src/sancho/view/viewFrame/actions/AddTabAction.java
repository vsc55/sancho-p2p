package sancho.view.viewFrame.actions;

import org.eclipse.jface.action.Action;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.TextDialog;
import sancho.view.utility.SResources;
import sancho.view.viewFrame.TabbedViewFrame;

public class AddTabAction extends Action {
   TabbedViewFrame viewFrame;

   public AddTabAction(TabbedViewFrame viewFrame) {
      super(SResources.getString("mi.d.addTab"));
      this.setImageDescriptor(SResources.getImageDescriptor("plus"));
      this.viewFrame = viewFrame;
   }

   public void run() {
      String name = new TextDialog(
            this.viewFrame.getCTabFolder().getShell(),
            DialogIcon.TAB,
            SResources.getString("dlg.tab.heading"),
            SResources.getString("dlg.tab.header"),
            "ac.name",
            SResources.getString("dlg.tab.name"),
            "b.add"
         )
         .ask();
      if (name != null) {
         this.viewFrame.createItem(name);
      }
   }
}
