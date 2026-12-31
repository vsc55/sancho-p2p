package sancho.view.preferences;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import sancho.model.mldonkey.OptionCollection;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;

/** Tells which of the options that were just saved are not used by the core until it restarts. */
class RestartDialog extends HeaderDialog {
   private static final int CHECK_DELAY = 200;
   private static final int MAX_CHECKS = 15;
   private static final int VALUE_WIDTH = 380;
   private final OptionCollection optionCollection;
   private final List<String> names;

   private RestartDialog(Shell shell, OptionCollection optionCollection, List<String> names) {
      super(shell, SResources.getString("menu.tools.preferences"));
      this.optionCollection = optionCollection;
      this.names = names;
      this.setTone(Tone.WARNING);
      this.setHeader(DialogIcon.POWER, SResources.getString("p.restartCore.heading"), SResources.getString("p.restartCore.info"));
   }

   // The core sends back each value that it accepts. The ones that it refuses are not in the notice.
   static void openWhenAccepted(Shell shell, OptionCollection optionCollection, Map<String, String> values, Runnable whenKnown) {
      if (!values.isEmpty()) {
         check(shell, optionCollection, new TreeMap<>(values), whenKnown, MAX_CHECKS);
      }
   }

   private static void check(Shell shell, OptionCollection optionCollection, Map<String, String> values, Runnable whenKnown, int checksLeft) {
      Display.getCurrent().timerExec(CHECK_DELAY, () -> {
         if (shell.isDisposed()) {
            return;
         }

         boolean allAccepted = values.entrySet().stream().allMatch(entry -> entry.getValue().equals(optionCollection.getValue(entry.getKey())));
         if (!allAccepted && checksLeft > 1) {
            check(shell, optionCollection, values, whenKnown, checksLeft - 1);
            return;
         }

         whenKnown.run();
         List<String> pending = values.keySet().stream().filter(optionCollection::isRestartPending).toList();
         if (!pending.isEmpty()) {
            new RestartDialog(shell, optionCollection, pending).open();
         }
      });
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);

      for (String name : this.names) {
         new Label(composite, SWT.NONE).setText(escape(name));
         String usedValue = PreferenceTab.getValueText(this.optionCollection.getUsedValue(name));
         String value = PreferenceTab.getValueText(this.optionCollection.getValue(name));
         Label label = new Label(composite, SWT.WRAP);
         label.setText(escape(usedValue + "  \u2192  " + value));
         GridData gridData = new GridData();
         gridData.widthHint = Math.min(VALUE_WIDTH, label.computeSize(SWT.DEFAULT, SWT.DEFAULT).x);
         label.setLayoutData(gridData);
      }

      return composite;
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.OK_ID, this.getAcceptText(), true);
   }
}
