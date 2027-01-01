package sancho.view.utility.dialogs;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import sancho.core.Sancho;
import sancho.model.mldonkey.Option;
import sancho.view.statusline.actions.RateBandwidthDialogAction;
import sancho.view.utility.MyMenuManager;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;

/** The limits of the core for speeds, slots and connections, with presets to change all of them at once. */
public class BandwidthDialog extends HeaderDialog {
   private static final int MAXIMUM = 1000000;
   private final BandwidthPreset currentSettings = new BandwidthPreset(SResources.getString("bw.default"));
   private final List<BandwidthPreset> presets = BandwidthPreset.load();
   private final Map<Option, Spinner> spinners = new LinkedHashMap<>();
   private String[] optionNames = BandwidthPreset.loadOptions();
   private BandwidthPreset selectedPreset = this.currentSettings;
   private Combo presetCombo;
   private Button renameButton;
   private Button deleteButton;
   private Composite optionArea;

   public BandwidthDialog(Shell shell) {
      super(shell == null ? new Shell() : shell, SResources.getString("dlg.bandwidth"));
      this.setBlockOnOpen(false);
      this.setHeader(DialogIcon.SPEED, SResources.getString("dlg.bandwidth"), SResources.getString("dlg.bandwidth.info"));
   }

   // The entry of this window, in a submenu with the presets if there are any.
   public static void addToMenu(Shell shell, IMenuManager menuManager) {
      List<Action> actions = new ArrayList<>();
      if (Sancho.hasCollectionFactory()) {
         String[] optionNames = BandwidthPreset.loadOptions();

         for (BandwidthPreset preset : BandwidthPreset.load()) {
            Map<Option, Integer> values = new LinkedHashMap<>();

            for (Option option : getOptions(optionNames)) {
               Integer value = preset.getValue(option.getName());
               if (value != null) {
                  values.put(option, value);
               }
            }

            if (!values.isEmpty()) {
               actions.add(new ApplyPresetAction(preset.getName(), values));
            }
         }
      }

      if (actions.isEmpty()) {
         menuManager.add(new RateBandwidthDialogAction(shell));
      } else {
         MyMenuManager subMenu = new MyMenuManager(SResources.getString("l.bandwidthSettings"));
         subMenu.setImageString("updown");
         subMenu.add(new RateBandwidthDialogAction(shell));
         subMenu.add(new Separator());
         actions.forEach(subMenu::add);
         menuManager.add(subMenu);
      }
   }

   // The ones that the core has, can be changed and are a number.
   private static List<Option> getOptions(String[] names) {
      List<Option> options = new ArrayList<>();
      if (Sancho.hasCollectionFactory()) {
         for (String name : names) {
            Option option = (Option)Sancho.getCore().getOptionCollection().get(name);
            if (option != null && option.canChange() && parse(option.getValue()) != null) {
               options.add(option);
            }
         }
      }

      return options;
   }

   private static Integer parse(String text) {
      try {
         return Integer.valueOf(text);
      } catch (NumberFormatException notANumber) {
         return null;
      }
   }

   protected String getAcceptText() {
      return SResources.getString("b.save");
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      this.createLabel(composite, "dlg.bandwidth.preset");
      Composite row = this.createRow(composite, 4);
      this.presetCombo = new Combo(row, SWT.READ_ONLY);
      this.presetCombo.setVisibleItemCount(10);
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.widthHint = this.convertWidthInCharsToPixels(30);
      this.presetCombo.setLayoutData(gridData);
      this.presetCombo.addListener(SWT.Selection, event -> this.selectPreset(this.presetCombo.getSelectionIndex()));
      this.createRowButton(row, "dlg.bandwidth.new", this::createPreset);
      this.renameButton = this.createRowButton(row, "b.rename", this::renamePreset);
      this.deleteButton = this.createRowButton(row, "b.delete", this::deletePreset);
      createLine(composite, 2);
      this.optionArea = new Composite(composite, SWT.NONE);
      this.optionArea.setLayout(WidgetFactory.createGridLayout(3, 0, 0, 10, 6, false));
      this.optionArea.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 2, 1));
      this.createOptions();
      this.updatePresets();
      return composite;
   }

   private Button createRowButton(Composite row, String labelKey, Runnable action) {
      Button button = new Button(row, SWT.PUSH);
      button.setText(SResources.getString(labelKey));
      button.addListener(SWT.Selection, event -> action.run());
      return button;
   }

   private void createOptions() {
      for (Control control : this.optionArea.getChildren()) {
         control.dispose();
      }

      this.spinners.clear();

      for (Option option : getOptions(this.optionNames)) {
         Label label = new Label(this.optionArea, SWT.NONE);
         label.setText(escape(option.getName()));
         label.setToolTipText(escape(option.getDescription()));
         label.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
         int value = this.getValue(option);
         Spinner spinner = this.createSpinner(this.optionArea, Math.min(0, value), Math.max(MAXIMUM, value), value, () -> {});
         spinner.setToolTipText(escape(option.getDescription()));
         this.spinners.put(option, spinner);
         Integer defaultValue = parse(option.getDefaultValue());
         Button button = this.createRowButton(this.optionArea, "l.default", () -> spinner.setSelection(defaultValue));
         button.setEnabled(defaultValue != null);
         button.setToolTipText(option.getDefaultValue());
      }
   }

   // A preset can lack an option that was chosen later: then it has the value that the core has now.
   private int getValue(Option option) {
      Integer value = this.selectedPreset.getValue(option.getName());
      return value == null ? parse(option.getValue()) : value;
   }

   private void storeValues() {
      this.spinners.forEach((option, spinner) -> this.selectedPreset.setValue(option.getName(), spinner.getSelection()));
   }

   // The first one of the list is what the core has now, and the presets go after it.
   private void selectPreset(int index) {
      this.storeValues();
      this.selectedPreset = index == 0 ? this.currentSettings : this.presets.get(index - 1);
      this.showPreset();
   }

   private void showPreset() {
      this.spinners.forEach((option, spinner) -> spinner.setSelection(this.getValue(option)));
      this.updatePresets();
   }

   private void updatePresets() {
      List<String> names = new ArrayList<>();
      names.add(this.currentSettings.getName());
      this.presets.forEach(preset -> names.add(preset.getName()));
      this.presetCombo.setItems(names.toArray(new String[0]));
      this.presetCombo.select(this.presets.indexOf(this.selectedPreset) + 1);
      this.renameButton.setEnabled(this.selectedPreset != this.currentSettings);
      this.deleteButton.setEnabled(this.selectedPreset != this.currentSettings && !this.selectedPreset.isBuiltIn());
   }

   private String askName(String headingKey, String infoKey, String name, String acceptKey) {
      return new TextDialog(
         this.getShell(),
         DialogIcon.SPEED,
         SResources.getString(headingKey),
         infoKey == null ? name : SResources.getString(infoKey),
         "dlg.bandwidth.name",
         name,
         acceptKey
      ).ask();
   }

   private void createPreset() {
      String name = this.askName("dlg.bandwidth.newHeading", "dlg.bandwidth.newInfo", "", "b.create");
      if (name != null) {
         BandwidthPreset preset = new BandwidthPreset(name);
         this.spinners.forEach((option, spinner) -> preset.setValue(option.getName(), spinner.getSelection()));
         this.presets.add(preset);
         this.selectedPreset = preset;
         this.updatePresets();
      }
   }

   private void renamePreset() {
      String name = this.askName("dlg.bandwidth.renameHeading", null, this.selectedPreset.getName(), "b.rename");
      if (name != null) {
         this.selectedPreset.setName(name);
         this.updatePresets();
      }
   }

   private void deletePreset() {
      this.presets.remove(this.selectedPreset);
      this.selectedPreset = this.currentSettings;
      this.showPreset();
   }

   protected void createButtonBarStart(Composite row) {
      this.createStartButton(row, "dlg.bandwidth.options", this::chooseOptions);
   }

   private void chooseOptions() {
      if (Sancho.hasCollectionFactory()) {
         String[] allOptions = Sancho.getCore().getOptionCollection().getAllIntOptions();
         String[] chosenOptions = getOptions(this.optionNames).stream().map(Option::getName).toArray(String[]::new);
         BandwidthOptionsDialog dialog = new BandwidthOptionsDialog(this.getShell(), allOptions, chosenOptions);
         if (dialog.open() == OK) {
            this.storeValues();
            this.optionNames = dialog.getChosenOptions();
            BandwidthPreset.saveOptions(this.optionNames);
            this.createOptions();
            this.getShell().pack();
         }
      }
   }

   protected void okPressed() {
      this.storeValues();
      BandwidthPreset.save(this.presets, this.optionNames);
      if (Sancho.hasCollectionFactory()) {
         this.spinners.forEach((option, spinner) -> {
            String value = String.valueOf(spinner.getSelection());
            if (!value.equals(option.getValue())) {
               option.setValue(value);
            }
         });
      }

      super.okPressed();
   }

   // Sends the values of a preset to the core.
   private static class ApplyPresetAction extends Action {
      private final Map<Option, Integer> values;

      ApplyPresetAction(String name, Map<Option, Integer> values) {
         super(name.replace("&", "&&"));
         this.values = values;
      }

      public void run() {
         if (Sancho.hasCollectionFactory()) {
            this.values.forEach((option, value) -> option.setValue(String.valueOf(value)));
         }
      }
   }
}
