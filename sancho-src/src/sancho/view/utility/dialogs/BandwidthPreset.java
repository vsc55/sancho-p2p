package sancho.view.utility.dialogs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.eclipse.jface.preference.PreferenceStore;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.SResources;

/** A set of values for the bandwidth options of the core, saved in the preferences of Sancho with a number from 1. */
class BandwidthPreset {
   private static final String OPTIONS_PREFERENCE = "bwPresets";
   // These always exist, with a translated name unless the user gives them another one.
   private static final int BUILT_IN = 3;
   private final int number;
   private String name;
   private final Map<String, Integer> values = new HashMap<>();

   private BandwidthPreset(int number, String name) {
      this.number = number;
      this.name = name;
   }

   // One that is not saved yet, or the current settings of the core.
   BandwidthPreset(String name) {
      this(0, name);
   }

   static String[] loadOptions() {
      String[] options = PreferenceLoader.loadStringArray(OPTIONS_PREFERENCE);
      return options.length > 0 ? options : PreferenceLoader.getPreferenceStore().getDefaultString(OPTIONS_PREFERENCE).split(";");
   }

   static void saveOptions(String[] options) {
      PreferenceLoader.setValue(OPTIONS_PREFERENCE, options);
      PreferenceLoader.saveStore();
   }

   static List<BandwidthPreset> load() {
      List<BandwidthPreset> presets = new ArrayList<>();

      for (int number = 1; number <= BUILT_IN || !loadName(number).isEmpty(); number++) {
         presets.add(new BandwidthPreset(number, loadName(number)));
      }

      return presets;
   }

   // The numbers can change, because one was deleted.
   static void save(List<BandwidthPreset> presets, String[] options) {
      PreferenceStore store = PreferenceLoader.getPreferenceStore();
      int oldCount = load().size();

      // All the values are read before the first one is written.
      for (BandwidthPreset preset : presets) {
         for (String option : options) {
            preset.getValue(option);
         }
      }

      for (int number = 1; number <= Math.max(oldCount, presets.size()); number++) {
         BandwidthPreset preset = number <= presets.size() ? presets.get(number - 1) : null;
         store.setValue(getNameKey(number), preset == null ? "" : preset.name);

         for (String option : options) {
            Integer value = preset == null ? null : preset.getValue(option);
            if (value == null) {
               store.setToDefault(getValueKey(number, option));
            } else {
               store.setValue(getValueKey(number, option), value.intValue());
            }
         }
      }

      PreferenceLoader.saveStore();
   }

   private static String getNameKey(int number) {
      return "bwPreset" + number + "_name";
   }

   private static String getValueKey(int number, String option) {
      return "bwPreset" + number + "_" + option;
   }

   private static String loadName(int number) {
      return PreferenceLoader.loadString(getNameKey(number));
   }

   boolean isBuiltIn() {
      return this.number > 0 && this.number <= BUILT_IN;
   }

   String getName() {
      return this.name.isEmpty() && this.isBuiltIn() ? SResources.getString("bw.preset" + this.number) : this.name;
   }

   void setName(String name) {
      this.name = name;
   }

   // Null if the preset was saved without that option.
   Integer getValue(String option) {
      if (!this.values.containsKey(option) && this.number > 0 && PreferenceLoader.contains(getValueKey(this.number, option))) {
         this.values.put(option, PreferenceLoader.loadInt(getValueKey(this.number, option)));
      }

      return this.values.get(option);
   }

   void setValue(String option, int value) {
      this.values.put(option, value);
   }
}
