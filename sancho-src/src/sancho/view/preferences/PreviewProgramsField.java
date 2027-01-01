package sancho.view.preferences;

import java.util.Map;
import java.util.StringTokenizer;
import java.util.TreeMap;
import org.eclipse.jface.preference.PreferenceStore;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.TextDialog;

/** The programs that open the files of some extensions, saved as "extension;program;...". */
class PreviewProgramsField extends PreferenceField.StringField {
   private static final String SEPARATOR = ";";
   private static final int VISIBLE_ROWS = 4;
   private final Map<String, String> programs = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
   private final Table table;
   private final Button removeButton;

   PreviewProgramsField(PreferenceTab tab, PreferenceStore store) {
      super(store, "previewExtensions");
      tab.withHelp("p.help.previewExtensions").addInfo("p.previewExtensionsInfo");
      Composite row = new Composite(tab.getContent(), SWT.NONE);
      row.setLayout(WidgetFactory.createGridLayout(2, 0, 0, 10, 0, false));
      row.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 3, 1));
      this.table = new Table(row, SWT.BORDER | SWT.FULL_SELECTION);
      this.table.setHeaderVisible(true);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.widthHint = 400;
      gridData.heightHint = VISIBLE_ROWS * this.table.getItemHeight();
      this.table.setLayoutData(gridData);
      this.createColumn("p.preview.extension", 90);
      this.createColumn("hm.program", 380);
      Composite buttons = new Composite(row, SWT.NONE);
      buttons.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 6, true));
      buttons.setLayoutData(new GridData(SWT.FILL, SWT.BEGINNING, false, false));
      this.createButton(buttons, "b.add", this::add);
      this.removeButton = this.createButton(buttons, "b.remove", this::remove);
      this.table.addListener(SWT.Selection, event -> this.removeButton.setEnabled(true));
      this.load();
   }

   private void createColumn(String key, int width) {
      TableColumn column = new TableColumn(this.table, SWT.NONE);
      column.setText(SResources.getString(key));
      column.setWidth(width);
   }

   private Button createButton(Composite composite, String key, Runnable action) {
      Button button = new Button(composite, SWT.PUSH);
      button.setText(SResources.getString(key));
      button.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      button.addListener(SWT.Selection, event -> action.run());
      return button;
   }

   protected void show(Object value) {
      this.programs.clear();
      StringTokenizer tokenizer = new StringTokenizer((String)value, SEPARATOR);

      while (tokenizer.countTokens() > 1) {
         this.programs.put(tokenizer.nextToken(), tokenizer.nextToken());
      }

      this.showPrograms();
   }

   private void showPrograms() {
      this.table.removeAll();
      this.programs.forEach((extension, program) -> new TableItem(this.table, SWT.NONE).setText(new String[]{extension, program}));
      this.removeButton.setEnabled(false);
      this.edited();
   }

   protected Object getValue() {
      StringBuilder value = new StringBuilder();
      this.programs.forEach((extension, program) -> value.append(extension).append(SEPARATOR).append(program).append(SEPARATOR));
      return value.toString();
   }

   private void add() {
      String extension = new TextDialog(
            this.table.getShell(), DialogIcon.FILE, SResources.getString("p.preview.addHeading"), SResources.getString("p.preview.addInfo"), "p.preview.extension", "", "b.next"
         )
         .withExample("mp3")
         .withValidator(text -> text.isEmpty() ? "" : text.matches("\\.?[^\\s.;=]+") ? null : SResources.getString("p.preview.invalid"))
         .ask();
      if (extension != null) {
         FileDialog dialog = new FileDialog(this.table.getShell(), SWT.OPEN);
         dialog.setFilterExtensions(PreferenceTab.getProgramExtensions());
         String program = dialog.open();
         if (program != null) {
            this.programs.put(extension.replace(".", ""), program);
            this.showPrograms();
         }
      }
   }

   private void remove() {
      for (TableItem item : this.table.getSelection()) {
         this.programs.remove(item.getText(0));
      }

      this.showPrograms();
   }
}
