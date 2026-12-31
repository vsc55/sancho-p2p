package sancho.view.preferences;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.dialogs.NoticeDialog;
import sancho.view.utility.dialogs.QuestionDialog;

// Startup check for the Windows file/URL associations. When enabled (preference
// "checkAssociations", default on) and some associations are completely missing, it offers
// to create them at user or machine level — or to stop asking. The registry read runs off
// the UI thread; only the dialog touches SWT.
public class AssociationChecker {
   private AssociationChecker() {
   }

   public static void checkAndPrompt(final Shell shell) {
      if (shell == null || shell.isDisposed()) {
         return;
      }

      if (!WinRegAssociations.isWindows() || !PreferenceLoader.loadBoolean("checkAssociations")) {
         return;
      }

      final Display display = shell.getDisplay();
      Thread thread = new Thread(new Runnable() {
         public void run() {
            // Querying the registry spawns reg.exe per key, so do it off the UI thread.
            final List<WinRegAssociations.AssocItem> missing = WinRegAssociations.missingItems();
            if (missing.isEmpty() || display.isDisposed()) {
               return;
            }

            display.asyncExec(new Runnable() {
               public void run() {
                  if (!shell.isDisposed()) {
                     prompt(shell, missing);
                  }
               }
            });
         }
      });
      thread.setDaemon(true);
      thread.start();
   }

   private static void prompt(Shell shell, List<WinRegAssociations.AssocItem> missing) {
      QuestionDialog dialog = new QuestionDialog(
         shell,
         HeaderDialog.Tone.NORMAL,
         DialogIcon.WINDOWS,
         SResources.getString("dlg.assoc.question"),
         SResources.getString("dlg.assoc.info"),
         SResources.getString("dlg.assoc.user")
      );
      dialog.withNames(missing.stream().map(item -> item.label).toList()).withCheck("l.assoc.dontAskAgain").withOther("dlg.assoc.machine").withCancel("dlg.assoc.notNow");
      int answer = dialog.open();
      if (dialog.isChecked()) {
         PreferenceLoader.getPreferenceStore().setValue("checkAssociations", false);
         PreferenceLoader.saveStore();
      }

      if (answer != QuestionDialog.CANCEL) {
         associate(shell, missing, answer == QuestionDialog.OK);
      }
   }

   private static void associate(Shell shell, List<WinRegAssociations.AssocItem> missing, boolean perUser) {
      List<WinRegAssociations.RegAction> actions = new ArrayList<>();
      for (WinRegAssociations.AssocItem item : missing) {
         actions.add(new WinRegAssociations.RegAction(item, true));
      }

      showResult(shell, WinRegAssociations.writeAndImport(actions, perUser));
   }

   static void showResult(Shell shell, boolean updated) {
      if (updated) {
         NoticeDialog.open(shell, DialogIcon.CHECK, SResources.getString("dlg.registry.updated"), SResources.getString("dlg.registry.updatedInfo"), "");
      } else {
         NoticeDialog.openProblem(shell, SResources.getString("dlg.registry.failed"), SResources.getString("dlg.registry.failedInfo"), "");
      }
   }
}
