package sancho.view.viewer.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.FormDialog;
import sancho.view.utility.SResources;
import sancho.view.viewer.GView;

public class SetMinDynamicColumnWidthAction extends Action {
   GView gView;

   public SetMinDynamicColumnWidthAction(GView gView) {
      super(SResources.getString("mi.setMinWidth"));
      this.gView = gView;
   }

   public void run() {
      MinWidthDialog dialog = new MinWidthDialog(this.gView.getShell(), this.gView.getMinDynamicColumnWidth());
      if (dialog.open() == 0) {
         this.gView.setMinDynamicColumnWidth(dialog.getWidth());
      }
   }

   // Dialog with a spinner and scale for choosing the minimum dynamic column width.
   private static class MinWidthDialog extends FormDialog {
      private static final int MAX_WIDTH = 1000;
      private int width;
      private Spinner spinner;

      MinWidthDialog(Shell shell, int width) {
         super(shell, SResources.getString("dlg.width.heading"));
         this.width = width;
         this.setHeader(DialogIcon.WIDTH, SResources.getString("dlg.width.heading"), SResources.getString("dlg.width.header"));
      }

      protected String getAcceptText() {
         return SResources.getString("b.save");
      }

      protected void createFields(Composite composite) {
         this.createLabel(composite, "dlg.width.pixels");
         this.spinner = this.createScale(composite, 0, MAX_WIDTH, 0, MAX_WIDTH, this.width);
      }

      protected String validate() {
         return null;
      }

      protected void okPressed() {
         this.width = this.spinner.getSelection();
         super.okPressed();
      }

      int getWidth() {
         return this.width;
      }
   }
}
