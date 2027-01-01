package sancho.view.preferences;

import java.util.function.Consumer;
import org.eclipse.jface.preference.ColorSelector;
import org.eclipse.jface.preference.PreferenceConverter;
import org.eclipse.jface.preference.PreferenceStore;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.FontData;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Spinner;
import org.eclipse.swt.widgets.Text;

/** The value of a preference in its control. Only a value that the user changes is saved. */
abstract class PreferenceField {
   protected final PreferenceStore store;
   protected final String name;
   private boolean available = true;
   private Object savedValue;
   private Runnable editListener = () -> {
   };

   protected PreferenceField(PreferenceStore store, String name) {
      this.store = store;
      this.name = name;
   }

   protected abstract Object read();

   protected abstract Object readDefault();

   protected abstract void write(Object value);

   protected abstract void show(Object value);

   protected abstract Object getValue();

   String getName() {
      return this.name;
   }

   // Told when the value in the control may be another one.
   void whenEdited(Runnable listener) {
      this.editListener = listener;
   }

   protected void edited() {
      this.editListener.run();
   }

   // The control can fix a value, such as a number out of its range, and that is not a change of the user.
   void load() {
      this.show(this.read());
      this.savedValue = this.getValue();
   }

   void loadDefault() {
      if (this.available) {
         this.show(this.readDefault());
         this.edited();
      }
   }

   boolean isAvailable() {
      return this.available;
   }

   // For an option that does nothing. It cannot be changed.
   void setUnavailable() {
      this.available = false;
      this.disable();
      this.load();
   }

   protected void disable() {
   }

   boolean isChanged() {
      return this.available && !this.getValue().equals(this.savedValue);
   }

   boolean isOutdated() {
      return !this.read().equals(this.savedValue);
   }

   void save() {
      if (this.isChanged()) {
         Object value = this.getValue();
         if (value.equals(this.readDefault())) {
            this.store.setToDefault(this.name);
         } else {
            this.write(value);
         }

         this.savedValue = value;
      }
   }

   static class Check extends PreferenceField {
      private final Button button;
      private Consumer<Boolean> listener = value -> {
      };

      Check(PreferenceStore store, String name, Button button) {
         super(store, name);
         this.button = button;
         button.addListener(SWT.Selection, event -> {
            this.listener.accept(button.getSelection());
            this.edited();
         });
      }

      // Also told of the current value.
      void whenChanged(Consumer<Boolean> valueListener) {
         this.listener = valueListener;
         valueListener.accept(this.button.getSelection());
      }

      protected Object read() {
         // Without its network it is off, also if it is saved as on.
         return this.isAvailable() && this.store.getBoolean(this.name);
      }

      protected Object readDefault() {
         return this.store.getDefaultBoolean(this.name);
      }

      protected void write(Object value) {
         this.store.setValue(this.name, (Boolean)value);
      }

      protected void show(Object value) {
         this.button.setSelection((Boolean)value);
         this.listener.accept((Boolean)value);
      }

      protected Object getValue() {
         return this.button.getSelection();
      }

      void setEnabled(boolean enabled) {
         this.button.setEnabled(enabled);
      }

      protected void disable() {
         this.button.setEnabled(false);
      }
   }

   static class Number extends PreferenceField {
      private final Spinner spinner;

      Number(PreferenceStore store, String name, Spinner spinner) {
         super(store, name);
         this.spinner = spinner;
         spinner.addModifyListener(event -> this.edited());
      }

      protected Object read() {
         return this.store.getInt(this.name);
      }

      protected Object readDefault() {
         return this.store.getDefaultInt(this.name);
      }

      protected void write(Object value) {
         this.store.setValue(this.name, (Integer)value);
      }

      protected void show(Object value) {
         this.spinner.setSelection((Integer)value);
      }

      protected Object getValue() {
         return this.spinner.getSelection();
      }

      protected void disable() {
         this.spinner.setEnabled(false);
      }
   }

   /** Base of the ones that are saved as a text. */
   abstract static class StringField extends PreferenceField {
      StringField(PreferenceStore store, String name) {
         super(store, name);
      }

      protected Object read() {
         return this.store.getString(this.name);
      }

      protected Object readDefault() {
         return this.store.getDefaultString(this.name);
      }

      protected void write(Object value) {
         this.store.setValue(this.name, (String)value);
      }
   }

   static class Line extends StringField {
      private final Text text;

      Line(PreferenceStore store, String name, Text text) {
         super(store, name);
         this.text = text;
         text.addModifyListener(event -> this.edited());
      }

      protected void show(Object value) {
         this.text.setText((String)value);
      }

      protected Object getValue() {
         return this.text.getText();
      }

      protected void disable() {
         this.text.setEnabled(false);
      }
   }

   /** One of several values, each one with its text in the list. */
   static class Choice extends StringField {
      private final Combo combo;
      private final String[] values;

      Choice(PreferenceStore store, String name, Combo combo, String[] values) {
         super(store, name);
         this.combo = combo;
         this.values = values;
         combo.addListener(SWT.Selection, event -> this.edited());
      }

      // An unknown value shows nothing, and stays as it is unless another one is chosen.
      protected void show(Object value) {
         this.combo.deselectAll();

         for (int i = 0; i < this.values.length; i++) {
            if (this.values[i].equals(value)) {
               this.combo.select(i);
            }
         }
      }

      protected Object getValue() {
         int index = this.combo.getSelectionIndex();
         return index < 0 ? this.read() : this.values[index];
      }
   }

   static class ColorValue extends PreferenceField {
      private final ColorSelector selector;

      ColorValue(PreferenceStore store, String name, ColorSelector selector) {
         super(store, name);
         this.selector = selector;
         selector.addListener(event -> this.edited());
      }

      protected Object read() {
         return PreferenceConverter.getColor(this.store, this.name);
      }

      protected Object readDefault() {
         return PreferenceConverter.getDefaultColor(this.store, this.name);
      }

      protected void write(Object value) {
         PreferenceConverter.setValue(this.store, this.name, (RGB)value);
      }

      protected void show(Object value) {
         this.selector.setColorValue((RGB)value);
      }

      protected Object getValue() {
         return this.selector.getColorValue();
      }
   }

   static class FontValue extends PreferenceField {
      private final Label label;
      private FontData fontData;

      FontValue(PreferenceStore store, String name, Label label) {
         super(store, name);
         this.label = label;
      }

      protected Object read() {
         return PreferenceConverter.getFontData(this.store, this.name);
      }

      protected Object readDefault() {
         return PreferenceConverter.getDefaultFontData(this.store, this.name);
      }

      protected void write(Object value) {
         PreferenceConverter.setValue(this.store, this.name, (FontData)value);
      }

      protected void show(Object value) {
         this.fontData = (FontData)value;
         this.label.setText(PreferenceTab.getFontText(this.fontData));
         this.label.setToolTipText(this.label.getText());
         this.edited();
      }

      protected Object getValue() {
         return this.fontData;
      }
   }
}
