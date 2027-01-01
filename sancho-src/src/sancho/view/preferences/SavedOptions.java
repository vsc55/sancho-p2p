package sancho.view.preferences;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import sancho.model.mldonkey.OptionCollection;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.dialogs.NoticeDialog;

/**
 * Tells what the core did with the options that were just saved: which ones it refused, and which ones wait for a restart.
 * The core sends back the ones that it accepts. For the others it says why, or nothing if it is an old one.
 */
class SavedOptions {
   private static final int CHECK_DELAY = 200;
   private static final int MAX_CHECKS = 15;
   private final Shell shell;
   private final OptionCollection optionCollection;
   private final Map<String, String> previousValues;
   private final Consumer<Boolean> refresh;

   private SavedOptions(Shell shell, OptionCollection optionCollection, Map<String, String> previousValues, Consumer<Boolean> refresh) {
      this.shell = shell;
      this.optionCollection = optionCollection;
      this.previousValues = new TreeMap<>(previousValues);
      this.refresh = refresh;
   }

   // The values are the ones before saving. The refresh is told if the notes of the options have changed too.
   static void tellResult(Shell shell, OptionCollection optionCollection, Map<String, String> previousValues, Consumer<Boolean> refresh) {
      if (!previousValues.isEmpty()) {
         new SavedOptions(shell, optionCollection, previousValues, refresh).check(MAX_CHECKS);
      }
   }

   private void check(int checksLeft) {
      Display.getCurrent().timerExec(CHECK_DELAY, () -> {
         if (this.shell.isDisposed()) {
            return;
         }

         if (checksLeft > 1 && !this.previousValues.keySet().stream().allMatch(this::isAnswered)) {
            this.check(checksLeft - 1);
         } else {
            this.tell();
         }
      });
   }

   private boolean isAccepted(String name) {
      return !this.previousValues.get(name).equals(this.optionCollection.getValue(name));
   }

   private boolean isAnswered(String name) {
      return this.isAccepted(name) || this.optionCollection.getRefusal(name) != null;
   }

   private void tell() {
      List<String> refusals = new ArrayList<>();
      for (String name : this.previousValues.keySet()) {
         String refusal = this.optionCollection.getRefusal(name);
         if (refusal != null) {
            refusals.add(refusal);
         }
      }

      boolean restartOption = this.previousValues.keySet().stream().anyMatch(this.optionCollection::needsRestart);
      this.refresh.accept(restartOption || !refusals.isEmpty());

      if (!refusals.isEmpty()) {
         String heading = refusals.size() == 1
            ? SResources.getString("p.refused.heading")
            : HeaderDialog.format("p.refused.headingSeveral", String.valueOf(refusals.size()));
         NoticeDialog.openProblem(this.shell, heading, SResources.getString("p.refused.info"), refusals.stream().collect(Collectors.joining("\n")));
      }

      List<String> pending = this.previousValues.keySet().stream().filter(this::isAccepted).filter(this.optionCollection::isRestartPending).toList();
      if (!pending.isEmpty() && !this.shell.isDisposed()) {
         new RestartDialog(this.shell, this.optionCollection, pending).open();
      }
   }
}
