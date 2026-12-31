package sancho.view.preferences;

import java.util.HashMap;
import java.util.Map;
import org.eclipse.jface.preference.PreferenceStore;
import sancho.model.mldonkey.Option;
import sancho.model.mldonkey.OptionCollection;

public class MLDonkeyPreferenceStore extends PreferenceStore {
   private final OptionCollection optionCollection;
   // Of the options that were saved, the values that they had.
   private final Map<String, String> previousValues = new HashMap<>();

   MLDonkeyPreferenceStore(OptionCollection optionCollection) {
      this.optionCollection = optionCollection;
   }

   OptionCollection getOptionCollection() {
      return this.optionCollection;
   }

   // The ones that were saved since the last time.
   Map<String, String> takePreviousValues() {
      Map<String, String> values = new HashMap<>(this.previousValues);
      this.previousValues.clear();
      return values;
   }

   public boolean contains(String name) {
      return this.optionCollection.containsKey(name);
   }

   public Option getOption(String name) {
      return (Option)this.optionCollection.get(name);
   }

   public boolean getBoolean(String name) {
      return this.contains(name) ? Boolean.valueOf(this.getOption(name).getValue()) : false;
   }

   public boolean getDefaultBoolean(String name) {
      return this.contains(name) ? Boolean.valueOf(this.getOption(name).getDefaultValue()) : false;
   }

   public int getDefaultInt(String name) {
      try {
         return this.contains(name) ? Integer.parseInt(this.getOption(name).getDefaultValue()) : 0;
      } catch (Exception exception) {
         return 0;
      }
   }

   public String getDefaultString(String name) {
      return this.contains(name) ? this.getOption(name).getDefaultValue() : "";
   }

   public int getInt(String name) {
      try {
         return this.contains(name) ? Integer.parseInt(this.getOption(name).getValue()) : 0;
      } catch (Exception exception) {
         return 0;
      }
   }

   public String getString(String name) {
      return this.contains(name) ? this.getOption(name).getValue() : "";
   }

   public void setToDefault(String name) {
      this.setValue(name, this.getDefaultString(name));
   }

   public void setValue(String name, boolean value) {
      this.setValue(name, value ? "true" : "false");
   }

   public void setValue(String name, int value) {
      this.setValue(name, String.valueOf(value));
   }

   public void setValue(String name, String value) {
      String currentValue = this.getString(name);
      if (currentValue == null || !currentValue.equals(value)) {
         this.optionCollection.forgetRefusal(name);
         this.previousValues.put(name, String.valueOf(currentValue));
         this.getOption(name).setValue(value);
      }
   }
}
