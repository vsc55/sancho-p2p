package sancho.view.transfer.downloads;

import java.util.List;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import sancho.model.mldonkey.File;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.FormDialog;

/** Asks for the priority of downloads, or for how much to change it. With several, it can grow from one to the next. */
class PriorityDialog extends FormDialog {
   static final int MAX_NEXT = 255;
   private static final int MAX = 200;
   private static final int SCALE_MAX = 100;
   private static final int MAX_STEP = 20;
   private final int fileCount;
   private final boolean relative;
   private int priority;
   private int step;
   private Spinner prioritySpinner;
   private Spinner stepSpinner;

   PriorityDialog(Shell shell, List<File> files, boolean relative) {
      super(shell, SResources.getString("m.d.priority"));
      this.fileCount = files.size();
      this.relative = relative;
      this.priority = relative ? 0 : files.get(0).getPriority();
      String description = this.fileCount == 1 ? files.get(0).getName() : format("ac.fileOwner.count", String.valueOf(this.fileCount));
      this.setHeader(DialogIcon.LEVEL, SResources.getString(relative ? "dlg.priority.relative" : "m.d.priority"), description);
   }

   int getPriority() {
      return this.priority;
   }

   int getStep() {
      return this.step;
   }

   protected String getAcceptText() {
      return SResources.getString("b.save");
   }

   protected void createFields(Composite composite) {
      this.createLabel(composite, this.relative ? "dlg.priority.add" : "m.d.priority");
      this.prioritySpinner = this.createScale(composite, -MAX, MAX, -SCALE_MAX, SCALE_MAX, this.priority);
      if (this.fileCount > 1) {
         this.createLabel(composite, "dlg.priority.step");
         this.stepSpinner = this.createScale(composite, -MAX_STEP, MAX_STEP, -MAX_STEP, MAX_STEP, 0);
         this.createWrappedLabel(composite, SResources.getString("dlg.priority.step.info"), WIDTH_IN_CHARS, 2);
      }
   }

   protected String validate() {
      return null;
   }

   protected void okPressed() {
      this.priority = this.prioritySpinner.getSelection();
      this.step = this.stepSpinner == null ? 0 : this.stepSpinner.getSelection();
      super.okPressed();
   }
}
