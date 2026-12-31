package sancho.view.utility;

import org.eclipse.jface.preference.PreferenceStore;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableItem;
import sancho.core.Sancho;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.FormDialog;

/**
 * Chooses which columns of a table, or tabs of the main window, are shown, and in which order. They are saved as a text
 * with a letter for each one, and another text with the hidden ones.
 */
public class IDSelector extends FormDialog {
   private static final int MINIMUM = 2;
   private static final int VISIBLE_ROWS = 12;
   private final String[] legend;
   private final String allIDs;
   private String leftIDs;
   private String rightIDs;
   private final String prefOption;
   private final String prefOptionOff;
   private TableItem hoverTableItem;
   private Table table;
   private boolean dragging;

   public IDSelector(Shell parentShell, String[] legend, String prefPrefix, String prefSuffix, String title, String heading, DialogIcon icon) {
      super(parentShell, title);
      this.setHeader(icon, heading, SResources.getString("dlg.selector.info"));
      this.setShellStyle(this.getShellStyle() | SWT.RESIZE | SWT.MAX);
      this.legend = legend;
      this.allIDs = createIDString(legend);
      this.prefOption = prefPrefix + prefSuffix;
      this.prefOptionOff = this.prefOption + "Off";
      this.setIDs(PreferenceLoader.loadString(this.prefOption), PreferenceLoader.loadString(this.prefOptionOff));
   }

   // The ones that are in none of the texts are shown.
   private void setIDs(String shown, String hidden) {
      this.leftIDs = hidden;
      this.rightIDs = shown.equals("") ? this.allIDs : shown;

      for (int i = 0; i < this.allIDs.length(); i++) {
         if (this.leftIDs.indexOf(this.allIDs.charAt(i)) == -1 && this.rightIDs.indexOf(this.allIDs.charAt(i)) == -1) {
            this.rightIDs = this.rightIDs + this.allIDs.charAt(i);
         }
      }
   }

   protected String getAcceptText() {
      return SResources.getString("b.save");
   }

   protected void createFields(Composite composite) {
      this.table = new Table(composite, SWT.BORDER | SWT.CHECK | SWT.FULL_SELECTION | SWT.SINGLE | SWT.V_SCROLL);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.heightHint = VISIBLE_ROWS * this.table.getItemHeight();
      this.table.setLayoutData(gridData);
      this.table.addListener(SWT.MouseDown, this::onMouseDown);
      this.table.addListener(SWT.MouseUp, this::onMouseUp);
      this.table.addListener(SWT.MouseMove, this::onMouseMove);
      this.table.addListener(SWT.Selection, event -> this.changed());
      this.createItems();
      Composite buttons = new Composite(composite, SWT.NONE);
      buttons.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 8, false));
      buttons.setLayoutData(new GridData(SWT.FILL, SWT.BEGINNING, false, false));
      this.createMoveButton(buttons, "l.up", -1);
      this.createMoveButton(buttons, "l.down", 1);
   }

   private void createMoveButton(Composite buttons, String labelKey, int offset) {
      Button button = new Button(buttons, SWT.PUSH);
      button.setText(SResources.getString(labelKey));
      this.setButtonLayoutData(button);
      button.addListener(SWT.Selection, event -> {
         int index = this.table.getSelectionIndex();
         if (index != -1 && index + offset >= 0 && index + offset < this.table.getItemCount()) {
            this.moveItem(index, offset);
         }
      });
   }

   protected void createButtonBarStart(Composite row) {
      this.createStartButton(row, "l.default", () -> {
         PreferenceStore store = PreferenceLoader.getPreferenceStore();
         this.setIDs(store.getDefaultString(this.prefOption), store.getDefaultString(this.prefOptionOff));
         this.table.removeAll();
         this.createItems();
         this.changed();
      });
   }

   protected String validate() {
      int count = 0;

      for (TableItem item : this.table.getItems()) {
         count += item.getChecked() ? 1 : 0;
      }

      return count < MINIMUM ? format("dlg.selector.minimum", String.valueOf(MINIMUM)) : null;
   }

   protected void okPressed() {
      this.refreshLists();
      super.okPressed();
   }

   private void onMouseMove(Event event) {
      Table table = (Table)event.widget;
      TableItem tableItem = table.getItem(new Point(event.x, event.y));
      if (tableItem != null) {
         if (this.hoverTableItem != null && this.hoverTableItem != tableItem) {
            this.hoverTableItem.setBackground(null);
         }

         if (this.dragging) {
            this.hoverTableItem = tableItem;
            this.hoverTableItem.setBackground(table.getDisplay().getSystemColor(22));
         }
      } else {
         this.dragging = false;
         if (this.hoverTableItem != null && !this.hoverTableItem.isDisposed()) {
            this.hoverTableItem.setBackground(null);
            this.hoverTableItem = null;
         }
      }
   }

   private void onMouseUp(Event event) {
      Table table = (Table)event.widget;
      TableItem tableItem = table.getItem(new Point(event.x, event.y));
      if (this.dragging) {
         if (this.hoverTableItem != null && table.getSelection().length > 0) {
            TableItem selectedItem = table.getSelection()[0];
            if (selectedItem != tableItem) {
               int selectionIndex = table.getSelectionIndex();
               boolean checked = selectedItem.getChecked();
               String id = (String)selectedItem.getData("ID");
               int legendIndex = id.charAt(0) - 'A';
               table.remove(selectionIndex);
               int newIndex = table.indexOf(this.hoverTableItem) + 1;
               TableItem newItem = new TableItem(table, 0, newIndex);
               newItem.setData("ID", id);
               newItem.setText(SResources.getString(this.legend[legendIndex]));
               newItem.setChecked(checked);
               table.setSelection(newIndex);
               this.hoverTableItem.setBackground(null);
               this.hoverTableItem = null;
            }
         }

         this.dragging = false;
      }
   }

   private void onMouseDown(Event event) {
      Table table = (Table)event.widget;
      TableItem tableItem = table.getItem(new Point(event.x, event.y));
      if (tableItem != null) {
         this.dragging = true;
         this.hoverTableItem = null;
      }
   }

   private void createItems() {
      for (int i = 0; i < this.rightIDs.length(); i++) {
         TableItem tableItem = new TableItem(this.table, 0);
         int legendIndex = this.rightIDs.charAt(i) - 'A';
         tableItem.setData("ID", "" + this.rightIDs.charAt(i));
         tableItem.setText(SResources.getString(this.legend[legendIndex]));
         tableItem.setChecked(true);
      }

      for (int i = 0; i < this.leftIDs.length(); i++) {
         TableItem tableItem = new TableItem(this.table, 0);
         int legendIndex = this.leftIDs.charAt(i) - 'A';
         tableItem.setData("ID", "" + this.leftIDs.charAt(i));
         tableItem.setText(SResources.getString(this.legend[legendIndex]));
      }
   }

   private void moveItem(int index, int offset) {
      TableItem tableItem = this.table.getItem(index);
      boolean checked = tableItem.getChecked();
      String id = (String)tableItem.getData("ID");
      int legendIndex = id.charAt(0) - 'A';
      this.table.remove(index);
      TableItem newItem = new TableItem(this.table, 0, index + offset);
      newItem.setData("ID", id);
      newItem.setText(SResources.getString(this.legend[legendIndex]));
      newItem.setChecked(checked);
      this.table.setSelection(index + offset);
   }

   public void savePrefs() {
      PreferenceStore preferenceStore = PreferenceLoader.getPreferenceStore();
      preferenceStore.setValue(this.prefOption, this.rightIDs);
      preferenceStore.setValue(this.prefOptionOff, this.leftIDs);
      PreferenceLoader.saveStore();

      if (Sancho.getCore() != null) {
         Sancho.getCore().updatePreferences();
      }
   }

   private void refreshLists() {
      TableItem[] items = this.table.getItems();
      this.leftIDs = "";
      this.rightIDs = "";

      for (int i = 0; i < items.length; i++) {
         if (items[i].getChecked()) {
            this.rightIDs = this.rightIDs + (String)items[i].getData("ID");
         } else {
            this.leftIDs = this.leftIDs + (String)items[i].getData("ID");
         }
      }
   }

   public static String createIDString(String[] legend) {
      StringBuffer buffer = new StringBuffer();

      for (int i = 0; i < legend.length; i++) {
         buffer.append(String.valueOf((char)(65 + i)));
      }

      return buffer.toString();
   }

   public static String getID(int index) {
      return String.valueOf((char)(65 + index));
   }

   public static String loadIDs(String prefName, String allIDs) {
      String prefNameOff = prefName + "Off";
      String rightIDs = PreferenceLoader.loadString(prefName);
      String leftIDs = PreferenceLoader.loadString(prefNameOff);

      for (int i = 0; i < rightIDs.length(); i++) {
         if (allIDs.indexOf(rightIDs.charAt(i)) == -1) {
            PreferenceStore preferenceStore = PreferenceLoader.getPreferenceStore();
            preferenceStore.setValue(prefName, allIDs);
            preferenceStore.setValue(prefNameOff, "");
            return allIDs;
         }
      }

      for (int i = 0; i < leftIDs.length(); i++) {
         if (allIDs.indexOf(leftIDs.charAt(i)) == -1) {
            PreferenceStore preferenceStore = PreferenceLoader.getPreferenceStore();
            leftIDs = "";
            preferenceStore.setValue(prefNameOff, "");
         }
      }

      for (int i = 0; i < allIDs.length(); i++) {
         if (rightIDs.indexOf(allIDs.charAt(i)) == -1 && leftIDs.indexOf(allIDs.charAt(i)) == -1) {
            rightIDs = rightIDs + allIDs.charAt(i);
         }
      }

      String filteredIDs = "";

      for (int i = 0; i < rightIDs.length(); i++) {
         if (leftIDs.indexOf(rightIDs.charAt(i)) == -1) {
            filteredIDs = filteredIDs + rightIDs.charAt(i);
         }
      }

      PreferenceStore preferenceStore = PreferenceLoader.getPreferenceStore();
      preferenceStore.setValue(prefName, filteredIDs);
      preferenceStore.setValue(prefNameOff, leftIDs);
      return filteredIDs;
   }
}
