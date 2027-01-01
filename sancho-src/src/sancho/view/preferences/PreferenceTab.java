package sancho.view.preferences;

import java.util.Arrays;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.eclipse.jface.preference.ColorSelector;
import org.eclipse.jface.preference.PreferenceStore;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.FontData;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.RowLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.DirectoryDialog;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.FontDialog;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Spinner;
import org.eclipse.swt.widgets.Text;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.dialogs.InfoButton;

/**
 * Some of the fields of a page, in groups with a title. The labels of all the groups are aligned. A text with "(*)" is of
 * an option that needs a restart, and one that ends with something in parentheses, such as "(seconds)", has it after the
 * number. A field can have a button with more help: withHelp(key).addText(...).
 * It can have a note after the value too, with withNote(...), except the ones of a path, a color or a font.
 */
class PreferenceTab {
   static final int COLUMNS = 3;
   private static final int MARGIN = 16;
   private static final int INFO_WIDTH = 600;
   private static final int SCROLL_STEP = 20;
   static final String RESTART_MARK = "(*)";
   private static final Pattern NOTE = Pattern.compile("(.*\\S)\\s*\\(([^()]+)\\)\\s*:?");
   private final CPreferencePage page;
   private final PreferenceStore store;
   private final ScrolledComposite scrolledComposite;
   private final Composite content;
   private boolean needsRestart;
   private String restartKey = "p.restart";
   private String nextHelpKey;
   private String nextNote;
   private String nextNoteToolTip;
   private Color nextNoteColor;

   PreferenceTab(CPreferencePage page, Composite parent) {
      this.page = page;
      this.store = page.getStore();
      this.scrolledComposite = new ScrolledComposite(parent, SWT.H_SCROLL | SWT.V_SCROLL);
      this.scrolledComposite.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
      this.scrolledComposite.setExpandHorizontal(true);
      this.scrolledComposite.setExpandVertical(true);
      this.scrolledComposite.getVerticalBar().setIncrement(SCROLL_STEP);
      this.scrolledComposite.addListener(
         SWT.Resize, event -> this.scrolledComposite.getVerticalBar().setPageIncrement(Math.max(SCROLL_STEP, this.scrolledComposite.getClientArea().height - SCROLL_STEP))
      );
      this.content = new Composite(this.scrolledComposite, SWT.NONE);
      this.content.setLayout(WidgetFactory.createGridLayout(COLUMNS, MARGIN, 14, 10, 8, false));
      this.scrolledComposite.setContent(this.content);
   }

   PreferenceStore getStore() {
      return this.store;
   }

   Composite getContent() {
      return this.content;
   }

   ScrolledComposite getControl() {
      return this.scrolledComposite;
   }

   // For the next field that is added.
   PreferenceTab withHelp(String key) {
      this.nextHelpKey = key;
      return this;
   }

   PreferenceTab withNote(String text, String toolTip, Color color) {
      this.nextNote = text;
      this.nextNoteToolTip = toolTip;
      this.nextNoteColor = color;
      return this;
   }

   private Label createNote(Composite parent) {
      Label label = new Label(parent, SWT.NONE);
      label.setText(HeaderDialog.escape(this.nextNote));
      label.setToolTipText(this.nextNoteToolTip);
      label.setForeground(this.nextNoteColor);
      this.nextNote = null;
      return label;
   }

   // What the options with "(*)" of this tab wait for, if it is not to open Sancho again.
   void setRestartKey(String key) {
      this.restartKey = key;
   }

   // The value of an option inside a sentence.
   static String getValueText(String value) {
      return value == null || value.isEmpty() ? SResources.getString("p.none") : value;
   }

   Color getNoteColor() {
      return HeaderDialog.mix(this.content.getForeground(), this.content.getBackground(), 70);
   }

   // Where to create the text of the next field: with help or a note, it shares the cell with it.
   private Composite createHelpCell(int columns) {
      Composite cell = new Composite(this.content, SWT.NONE);
      cell.setLayout(WidgetFactory.createGridLayout(3, 0, 0, 5, 0, false));
      cell.setLayoutData(new GridData(SWT.BEGINNING, SWT.CENTER, false, false, columns, 1));
      return cell;
   }

   private void createHelpButton(Composite cell) {
      new InfoButton(cell, SResources.getString(this.nextHelpKey));
      this.nextHelpKey = null;
   }

   // After the last field.
   void finish() {
      if (this.needsRestart) {
         this.addInfo(this.restartKey);
      }

      this.updateSize();
   }

   // After something was shown or hidden.
   void updateSize() {
      this.content.layout(true, true);
      this.scrolledComposite.setMinSize(this.content.computeSize(SWT.DEFAULT, SWT.DEFAULT));
   }

   void addGroup(String titleKey) {
      this.addGroup(titleKey, true);
   }

   void addGroup(String titleKey, boolean withLine) {
      if (withLine && this.content.getChildren().length > 0) {
         new Label(this.content, SWT.SEPARATOR | SWT.HORIZONTAL).setLayoutData(this.span(COLUMNS));
      }

      Label label = new Label(this.content, SWT.NONE);
      label.setText(HeaderDialog.escape(HeaderDialog.getLabelText(titleKey)));
      label.setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DIALOG_FONT));
      label.setLayoutData(this.span(COLUMNS));
   }

   Label addInfo(String key) {
      boolean hasHelp = this.nextHelpKey != null;
      Composite parent = hasHelp ? this.createHelpCell(COLUMNS) : this.content;
      Label label = new Label(parent, SWT.WRAP);
      label.setText(HeaderDialog.escape(getInfo(key)));
      label.setForeground(HeaderDialog.mix(this.content.getForeground(), this.content.getBackground(), 70));
      GridData gridData = hasHelp ? new GridData() : this.span(COLUMNS);
      gridData.widthHint = hasHelp ? Math.min(INFO_WIDTH, label.computeSize(SWT.DEFAULT, SWT.DEFAULT).x) : INFO_WIDTH;
      label.setLayoutData(gridData);
      if (hasHelp) {
         this.createHelpButton(parent);
      }

      return label;
   }

   // Without a first line such as "*** Optional ***".
   static String getInfo(String key) {
      return SResources.getString(key).replaceFirst("^\\*{3}[^\\n]*\\n", "").trim();
   }

   private GridData span(int columns) {
      return new GridData(SWT.FILL, SWT.CENTER, true, false, columns, 1);
   }

   private String getText(String text) {
      String clean = text.replace(RESTART_MARK, "").trim().replaceFirst("\\s*:$", "");
      if (text.contains(RESTART_MARK)) {
         this.needsRestart = true;
         return clean + " *";
      } else {
         return clean;
      }
   }

   Label addLabel(Composite composite, String text) {
      boolean hasHelp = this.nextHelpKey != null;
      Composite parent = hasHelp ? this.createHelpCell(1) : composite;
      Label label = new Label(parent, SWT.NONE);
      label.setText(HeaderDialog.escape(this.getText(text)));
      if (hasHelp) {
         this.createHelpButton(parent);
      }

      return label;
   }

   private Composite createRow(int columns) {
      Composite row = new Composite(this.content, SWT.NONE);
      row.setLayout(WidgetFactory.createGridLayout(columns, 0, 0, 10, 0, false));
      row.setLayoutData(this.span(COLUMNS - 1));
      return row;
   }

   // Several short options in a line, which goes on below if there is no space.
   Composite addLine() {
      Composite line = new Composite(this.content, SWT.NONE);
      RowLayout layout = new RowLayout(SWT.HORIZONTAL);
      layout.center = true;
      layout.spacing = 24;
      layout.marginLeft = 0;
      layout.marginTop = 0;
      layout.marginBottom = 0;
      line.setLayout(layout);
      line.setLayoutData(this.span(COLUMNS));
      return line;
   }

   PreferenceField.Check addCheck(Composite line, String name, String labelKey) {
      Button button = new Button(line, SWT.CHECK);
      button.setText(HeaderDialog.escape(SResources.getString(labelKey)));
      return this.add(new PreferenceField.Check(this.store, name, button));
   }

   // "Every 4 hours", with a check. The units are the ends of their keys.
   void addInterval(Composite line, String checkName, String labelKey, String numberName, String unitName, String unitKey, String... units) {
      Composite cell = new Composite(line, SWT.NONE);
      cell.setLayout(WidgetFactory.createGridLayout(3, 0, 0, 6, 0, false));
      PreferenceField.Check check = this.addCheck(cell, checkName, labelKey);
      Spinner spinner = this.createSpinner(cell, 1, 999);
      this.add(new PreferenceField.Number(this.store, numberName, spinner));
      Combo combo = new Combo(cell, SWT.READ_ONLY);
      combo.setItems(Arrays.stream(units).map(unit -> SResources.getString(unitKey + unit)).toArray(String[]::new));
      this.ignoreWheel(combo);
      this.add(new PreferenceField.Choice(this.store, unitName, combo, units));
      check.whenChanged(checked -> {
         spinner.setEnabled(checked);
         combo.setEnabled(checked);
      });
   }

   // In two columns, each one with its text after it. The names of the preferences, each one followed by the key of its text.
   void addCounts(Runnable listener, String... namesAndKeys) {
      Composite grid = new Composite(this.content, SWT.NONE);
      grid.setLayout(WidgetFactory.createGridLayout(2, 0, 0, 28, 8, true));
      grid.setLayoutData(this.span(COLUMNS));

      for (int i = 0; i < namesAndKeys.length; i += 2) {
         Composite cell = new Composite(grid, SWT.NONE);
         cell.setLayout(WidgetFactory.createGridLayout(2, 0, 0, 10, 0, false));
         cell.setLayoutData(this.span(1));
         // At least one in all.
         Spinner spinner = this.createSpinner(cell, i == 0 ? 1 : 0, 999);
         new Label(cell, SWT.NONE).setText(HeaderDialog.escape(SResources.getString(namesAndKeys[i + 1])));
         this.add(new PreferenceField.Number(this.store, namesAndKeys[i], spinner));
         spinner.addListener(SWT.Modify, event -> listener.run());
      }
   }

   private Spinner createSpinner(Composite composite, int minimum, int maximum) {
      Spinner spinner = new Spinner(composite, SWT.BORDER);
      spinner.setMaximum(maximum);
      spinner.setMinimum(minimum);
      GridData gridData = new GridData();
      gridData.widthHint = this.getCharWidth(maximum - (long)minimum > 1000000 ? 14 : 8);
      spinner.setLayoutData(gridData);
      this.ignoreWheel(spinner);
      return spinner;
   }

   <T extends PreferenceField> T add(T field) {
      field.load();
      this.page.addField(field);
      return field;
   }

   PreferenceField.Check addCheck(String name, String labelKey) {
      return this.addCheckText(name, SResources.getString(labelKey), null);
   }

   PreferenceField.Check addCheckText(String name, String text, String toolTip) {
      boolean hasHelp = this.nextHelpKey != null;
      boolean sharesCell = hasHelp || this.nextNote != null;
      Composite parent = sharesCell ? this.createHelpCell(COLUMNS) : this.content;
      Button button = new Button(parent, SWT.CHECK);
      button.setText(HeaderDialog.escape(this.getText(text)));
      button.setToolTipText(toolTip);
      button.setLayoutData(new GridData(SWT.BEGINNING, SWT.CENTER, false, false, sharesCell ? 1 : COLUMNS, 1));
      if (hasHelp) {
         this.createHelpButton(parent);
      }

      if (this.nextNote != null) {
         this.createNote(parent);
      }

      return this.add(new PreferenceField.Check(this.store, name, button));
   }

   PreferenceField addNumber(String name, String labelKey, int minimum, int maximum) {
      return this.addNumberText(name, SResources.getString(labelKey), null, minimum, maximum);
   }

   PreferenceField addNumberText(String name, String text, String toolTip, int minimum, int maximum) {
      Matcher matcher = NOTE.matcher(text.replace(RESTART_MARK, "").trim());
      boolean hasNote = toolTip == null && matcher.matches();
      this.addLabel(this.content, hasNote ? matcher.group(1) + (text.contains(RESTART_MARK) ? RESTART_MARK : "") : text).setToolTipText(toolTip);
      Composite row = this.createRow(2);
      Spinner spinner = this.createSpinner(row, minimum, maximum);
      if (hasNote) {
         this.withNote(matcher.group(2), null, this.getNoteColor());
      }

      if (this.nextNote != null) {
         this.createNote(row);
      }

      return this.add(new PreferenceField.Number(this.store, name, spinner));
   }

   private int getCharWidth(int count) {
      GC gc = new GC(this.content);
      gc.setFont(JFaceResources.getDialogFont());
      int width = (int)(gc.getFontMetrics().getAverageCharacterWidth() * count);
      gc.dispose();
      return width;
   }

   // The wheel moves the page. If not, it would change a value when the pointer passes over it.
   void ignoreWheel(Control control) {
      control.addListener(SWT.MouseWheel, event -> {
         event.doit = false;
         Point origin = this.scrolledComposite.getOrigin();
         this.scrolledComposite.setOrigin(origin.x, origin.y - event.count * SCROLL_STEP);
      });
   }

   private Text createText(Composite composite, int columns) {
      Text text = new Text(composite, SWT.BORDER);
      GridData gridData = this.span(columns);
      gridData.widthHint = this.getCharWidth(30);
      text.setLayoutData(gridData);
      return text;
   }

   PreferenceField addText(String name, String labelKey) {
      return this.addText(name, SResources.getString(labelKey), null);
   }

   PreferenceField addText(String name, String text, String toolTip) {
      this.addLabel(this.content, text).setToolTipText(toolTip);
      boolean hasNote = this.nextNote != null;
      Text line = this.createText(this.content, hasNote ? 1 : COLUMNS - 1);
      if (hasNote) {
         this.createNote(this.content);
      }

      return this.add(new PreferenceField.Line(this.store, name, line));
   }

   // Two texts in a line, such as a name and an address.
   void addPair(String label, String firstName, String firstKey, String secondName, String secondKey) {
      this.addLabel(this.content, label);
      Composite row = this.createRow(2);
      Text first = this.createText(row, 1);
      ((GridData)first.getLayoutData()).grabExcessHorizontalSpace = false;
      ((GridData)first.getLayoutData()).widthHint = this.getCharWidth(20);
      first.setMessage(HeaderDialog.getLabelText(firstKey));
      this.add(new PreferenceField.Line(this.store, firstName, first));
      Text second = this.createText(row, 1);
      second.setMessage(HeaderDialog.getLabelText(secondKey));
      this.add(new PreferenceField.Line(this.store, secondName, second));
   }

   void addFile(String name, String labelKey, String... extensions) {
      this.addPath(name, labelKey, "p.none", () -> {
         FileDialog dialog = new FileDialog(this.content.getShell(), SWT.OPEN);
         dialog.setFilterExtensions(extensions);
         return dialog.open();
      });
   }

   void addProgram(String name, String labelKey) {
      this.addFile(name, labelKey, getProgramExtensions());
   }

   static String[] getProgramExtensions() {
      return new String[]{SWT.getPlatform().equals("win32") ? "*.exe;*.bat" : "*"};
   }

   void addFolder(String name, String labelKey) {
      this.addFolder(name, labelKey, "p.none");
   }

   // The other text is what it uses while it is empty.
   void addFolder(String name, String labelKey, String emptyKey) {
      this.addPath(name, labelKey, emptyKey, () -> new DirectoryDialog(this.content.getShell()).open());
   }

   private void addPath(String name, String labelKey, String emptyKey, Supplier<String> chooser) {
      this.addLabel(this.content, SResources.getString(labelKey));
      Text text = this.createText(this.content, 1);
      text.setMessage(SResources.getString(emptyKey));
      this.createButton("b.browse", () -> {
         String path = chooser.get();
         if (path != null) {
            text.setText(path);
         }
      });
      this.add(new PreferenceField.Line(this.store, name, text));
   }

   Button createButton(String labelKey, Runnable action) {
      Button button = new Button(this.content, SWT.PUSH);
      button.setText(SResources.getString(labelKey));
      button.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, false, false));
      button.addListener(SWT.Selection, event -> action.run());
      return button;
   }

   void addChoice(String name, String labelKey, String[] values, String[] texts) {
      this.addLabel(this.content, SResources.getString(labelKey));
      Combo combo = new Combo(this.content, SWT.READ_ONLY);
      combo.setItems(texts);
      combo.setVisibleItemCount(Math.min(20, texts.length));
      combo.setLayoutData(this.span(COLUMNS - 1));
      this.ignoreWheel(combo);
      this.add(new PreferenceField.Choice(this.store, name, combo, values));
   }

   // The names of the preferences, each one followed by the key of its text.
   void addColors(String... namesAndKeys) {
      Composite grid = new Composite(this.content, SWT.NONE);
      grid.setLayout(WidgetFactory.createGridLayout(2, 0, 0, 28, 6, true));
      grid.setLayoutData(this.span(COLUMNS));

      for (int i = 0; i < namesAndKeys.length; i += 2) {
         Composite cell = new Composite(grid, SWT.NONE);
         cell.setLayout(WidgetFactory.createGridLayout(2, 0, 0, 10, 0, false));
         cell.setLayoutData(this.span(1));
         Label label = this.addLabel(cell, SResources.getString(namesAndKeys[i + 1]));
         label.setLayoutData(this.span(1));
         ColorSelector selector = new ColorSelector(cell);
         selector.getButton().setToolTipText(label.getText());
         this.add(new PreferenceField.ColorValue(this.store, namesAndKeys[i], selector));
      }
   }

   void addFont(String name, String labelKey) {
      this.addLabel(this.content, SResources.getString(labelKey));
      Label value = new Label(this.content, SWT.NONE);
      value.setLayoutData(this.span(1));
      PreferenceField.FontValue field = this.add(new PreferenceField.FontValue(this.store, name, value));
      Button button = this.createButton("b.change", () -> {
         FontDialog dialog = new FontDialog(this.content.getShell());
         dialog.setEffectsVisible(false);
         dialog.setFontList(new FontData[]{(FontData)field.getValue()});
         FontData chosen = dialog.open();
         if (chosen != null) {
            field.show(chosen);
         }
      });
      button.setText(button.getText() + "...");
   }

   static String getFontText(FontData fontData) {
      String style = "";
      if ((fontData.getStyle() & SWT.BOLD) != 0) {
         style += ", " + SResources.getString("p.font.bold");
      }

      if ((fontData.getStyle() & SWT.ITALIC) != 0) {
         style += ", " + SResources.getString("p.font.italic");
      }

      return HeaderDialog.escape(fontData.getName()) + ", " + fontData.getHeight() + style;
   }
}
