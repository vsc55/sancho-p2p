package sancho.view.preferences;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.program.Program;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import sancho.core.Sancho;
import sancho.utility.SwissArmy;
import sancho.view.preferences.SettingsCopies.Copy;
import sancho.view.preferences.SettingsCopies.Kind;
import sancho.view.preferences.SettingsCopies.Rule;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.ConfirmDialog;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.dialogs.NoticeDialog;
import sancho.view.utility.dialogs.QuestionDialog;
import sancho.view.utility.dialogs.SectionBar;
import sancho.view.utility.dialogs.UnderlineTabRenderer;

/** When the settings are copied, which copies are kept, and the ones that there are. */
class CopiesPreferencePage extends CPreferencePage {
   private static final int COLUMNS = 3;
   private static final int VISIBLE_ROWS = 5;
   private static final int[] COLUMN_WEIGHTS = {18, 22, 21, 39};
   private final SettingsStore settings;
   private List<Copy> copies = List.of();
   private Label lastLabel;
   private Label nextLabel;
   private Label countLabel;
   private Label keepLabel;
   private Label rangeLabel;
   private CopyTimeline timeline;
   private Table table;
   private Button restoreButton;
   private Button deleteButton;

   CopiesPreferencePage(SettingsStore settings) {
      super(DialogIcon.SAVE, SResources.getString("copies.title"), SResources.getString("copies.info"), settings);
      this.settings = settings;
   }

   protected void createContents(Composite parent) {
      CTabFolder tabFolder = UnderlineTabRenderer.createTabFolder(parent);
      this.createScheduleTab(createTab(this, tabFolder, DialogIcon.CLOCK, "copies.schedule"));
      this.createCopiesTab(createTab(this, tabFolder, DialogIcon.LIST, "copies.saved"));
      tabFolder.setSelection(0);
      this.selectionChanged();
      this.refreshCopies(null);
   }

   private void createScheduleTab(PreferenceTab tab) {
      Composite panel = HeaderDialog.createPanel(tab.getContent(), DialogIcon.CLOCK, SResources.getString("copies.status"));
      ((GridData)panel.getLayoutData()).horizontalSpan = COLUMNS;
      panel.setLayout(WidgetFactory.createGridLayout(COLUMNS, 12, 10, 20, 8, true));
      ((GridData)panel.getChildren()[0].getLayoutData()).horizontalSpan = COLUMNS;
      this.lastLabel = this.createValue(panel, "copies.status.last");
      this.nextLabel = this.createValue(panel, "copies.status.next");
      this.countLabel = this.createValue(panel, "copies.status.count");
      tab.addGroup("copies.when");
      Composite line = tab.addLine();
      tab.addCheck(line, "copyOnOpen", "copies.onOpen");
      tab.addCheck(line, "copyOnClose", "copies.onClose");
      tab.addInterval(line, "copyOnInterval", "copies.every", "copyInterval", "copyIntervalUnit", "copies.unit.", "hours", "days", "weeks");
      tab.addInfo("copies.noRepeat");
      tab.addGroup("copies.which");
      tab.addCounts(
         this::updateKeepLabel,
         Rule.LAST.preference, "copies.keep.last",
         Rule.WEEK.preference, "copies.keep.weeks",
         Rule.DAY.preference, "copies.keep.days",
         Rule.MONTH.preference, "copies.keep.months"
      );
      this.keepLabel = tab.addInfo("copies.keepInfo");
      this.updateKeepLabel();
      tab.addGroup("copies.where");
      tab.addFolder("copyFolder", "copies.folder", "copies.folderDefault");
      tab.addInfo("copies.folderInfo");
      tab.finish();
   }

   private Label createValue(Composite panel, String labelKey) {
      Composite cell = new Composite(panel, SWT.NONE);
      cell.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 1, false));
      cell.setLayoutData(new GridData(SWT.FILL, SWT.BEGINNING, true, false));
      Label label = new Label(cell, SWT.NONE);
      label.setText(HeaderDialog.escape(SResources.getString(labelKey)));
      label.setForeground(HeaderDialog.mix(panel.getForeground(), panel.getBackground(), 70));
      Label value = new Label(cell, SWT.NONE);
      value.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      return value;
   }

   private void updateKeepLabel() {
      if (this.keepLabel != null) {
         int count = 0;

         for (PreferenceField field : this.getFields()) {
            if (Arrays.stream(Rule.values()).anyMatch(rule -> rule.preference.equals(field.getName()))) {
               count += (Integer)field.getValue();
            }
         }

         this.keepLabel.setText(HeaderDialog.escape(HeaderDialog.format("copies.keepInfo", String.valueOf(count))));
      }
   }

   private void createCopiesTab(PreferenceTab tab) {
      Composite content = tab.getContent();
      this.createTimeline(content);
      this.createTable(content);
      Composite row = new Composite(content, SWT.NONE);
      row.setLayout(WidgetFactory.createGridLayout(4, 0, 0, 8, 0, false));
      row.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, COLUMNS, 1));
      Button makeButton = this.createButton(row, "copies.make", this::makeCopy);
      makeButton.setLayoutData(new GridData(SWT.BEGINNING, SWT.CENTER, true, false));
      this.restoreButton = this.createButton(row, "copies.restore", this::restore);
      this.deleteButton = this.createButton(row, "ac.button.delete", this::delete);
      this.createButton(row, "copies.openFolder", this::openFolder);
      this.createKindsPanel(content);
      tab.finish();
   }

   private void createTimeline(Composite content) {
      Color background = content.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND);
      Composite area = new Composite(content, SWT.BORDER);
      area.setLayout(WidgetFactory.createGridLayout(2, 8, 6, 8, 2, false));
      area.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, COLUMNS, 1));
      area.setBackground(background);
      this.rangeLabel = new Label(area, SWT.NONE);
      this.rangeLabel.setBackground(background);
      this.rangeLabel.setForeground(content.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND));
      this.rangeLabel.setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DIALOG_FONT));
      this.rangeLabel.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      SectionBar ranges = new SectionBar(area, index -> {
         this.timeline.setRange(CopyTimeline.Range.values()[index]);
         this.updateRangeLabel();
      });
      ranges.setBackground(background);
      ranges.addSection(SResources.getString("copies.range.week"));
      ranges.addSection(SResources.getString("copies.range.month"));
      ranges.addSection(SResources.getString("l.all"));
      this.timeline = new CopyTimeline(area, this::select);
      this.timeline.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
      ranges.select(CopyTimeline.Range.ALL.ordinal());
   }

   private void updateRangeLabel() {
      LocalDateTime first = this.timeline.getFirstDay().atStartOfDay();
      LocalDateTime last = this.timeline.getLastDay().atStartOfDay();
      String text = HeaderDialog.format("copies.range", first.format(SettingsCopies.SHOWN_DAY), last.format(SettingsCopies.SHOWN_DAY));
      this.rangeLabel.setText(HeaderDialog.escape(this.copies.isEmpty() ? SResources.getString("copies.empty") : text));
   }

   private void createTable(Composite content) {
      this.table = new Table(content, SWT.BORDER | SWT.MULTI | SWT.FULL_SELECTION | SWT.V_SCROLL);
      this.table.setHeaderVisible(true);
      new TableColumn(this.table, SWT.LEFT).setText(SResources.getString("status.type"));
      new TableColumn(this.table, SWT.LEFT).setText(SResources.getString("servers.version"));
      new TableColumn(this.table, SWT.LEFT).setText(SResources.getString("status.time"));
      new TableColumn(this.table, SWT.LEFT).setText(SResources.getString("copies.reason"));
      this.table.addListener(SWT.Selection, event -> this.selectionChanged());
      this.table.addListener(SWT.Resize, event -> this.layoutColumns());
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true, COLUMNS, 1);
      gridData.widthHint = 500;
      gridData.heightHint = VISIBLE_ROWS * this.table.getItemHeight();
      this.table.setLayoutData(gridData);
   }

   // Without the scroll bar.
   private void layoutColumns() {
      int width = this.table.getClientArea().width;

      for (int i = 0; i < COLUMN_WEIGHTS.length; i++) {
         this.table.getColumn(i).setWidth(width * COLUMN_WEIGHTS[i] / 100);
      }
   }

   private Button createButton(Composite row, String key, Runnable action) {
      Button button = new Button(row, SWT.PUSH);
      button.setText(SResources.getString(key));
      button.addListener(SWT.Selection, event -> action.run());
      return button;
   }

   private void createKindsPanel(Composite content) {
      Composite panel = new Composite(content, SWT.NONE);
      panel.setLayout(WidgetFactory.createGridLayout(COLUMNS, 0, 0, 10, 4, false));
      panel.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, COLUMNS, 1));

      for (Kind kind : Kind.values()) {
         Canvas canvas = new Canvas(panel, SWT.NO_FOCUS);
         int size = CopyTimeline.MARK_SIZE + 4;
         GridData gridData = new GridData();
         gridData.widthHint = size;
         gridData.heightHint = size;
         canvas.setLayoutData(gridData);
         canvas.addListener(SWT.Paint, event -> CopyTimeline.drawMark(event.gc, kind, size / 2, size / 2, canvas.getBackground()));
         Label name = new Label(panel, SWT.NONE);
         name.setText(HeaderDialog.escape(kind.getText()));
         name.setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DIALOG_FONT));
         Label info = new Label(panel, SWT.WRAP);
         info.setText(HeaderDialog.escape(SResources.getString(kind.getInfoKey())));
         gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
         gridData.widthHint = 400;
         info.setLayoutData(gridData);
      }
   }

   // Read in another thread, because the folder can be in a computer that does not answer.
   private void refreshCopies(Copy selected) {
      Display display = this.table.getDisplay();
      Thread thread = new Thread(() -> {
         List<Copy> foundCopies = this.settings.getCopies();
         if (!display.isDisposed()) {
            display.asyncExec(() -> this.showCopies(foundCopies, selected));
         }
      }, "settings copies");
      thread.setDaemon(true);
      thread.start();
   }

   private void showCopies(List<Copy> foundCopies, Copy selected) {
      if (this.table.isDisposed()) {
         return;
      }

      this.copies = foundCopies;
      Map<Copy, Set<Rule>> rules = SettingsCopies.getRules(this.copies, this.settings::getCopyCount);
      this.table.removeAll();

      for (Copy copy : this.copies) {
         TableItem item = new TableItem(this.table, SWT.NONE);
         item.setData(copy);
         item.setText(new String[]{copy.kind().getText(), copy.getShownVersion(), copy.getShownTime(), getReason(copy, rules.get(copy))});
      }

      this.layoutColumns();
      this.timeline.setCopies(this.copies);
      this.updateRangeLabel();
      this.updateStatus();
      if (selected != null) {
         this.select(selected);
      } else {
         this.selectionChanged();
      }
   }

   private static String getReason(Copy copy, Set<Rule> rules) {
      if (copy.kind() != Kind.SCHEDULED) {
         return SResources.getString(copy.kind() == Kind.MANUAL ? "copies.reason.manual" : "copies.reason.version");
      }

      String text = rules.stream().map(Rule::getText).collect(Collectors.joining(", "));
      return text.isEmpty() ? SResources.getString("copies.reason.none") : text.substring(0, 1).toUpperCase(SResources.getLocale()) + text.substring(1);
   }

   private void updateStatus() {
      List<Copy> scheduled = this.copies.stream().filter(copy -> copy.kind() == Kind.SCHEDULED).toList();
      this.lastLabel.setText(scheduled.isEmpty() ? SResources.getString("p.none") : scheduled.get(0).getShownTime());
      this.nextLabel.setText(HeaderDialog.escape(this.getNextText()));
      long size = scheduled.stream().mapToLong(copy -> copy.file().length()).sum();
      this.countLabel.setText(scheduled.size() + " (" + SwissArmy.calcStringSize(size) + ")");
      this.lastLabel.getParent().getParent().layout(true, true);
   }

   private String getNextText() {
      CopyScheduler scheduler = PreferenceLoader.getCopyScheduler();
      LocalDateTime next = scheduler == null ? null : scheduler.getNextTime();
      if (next != null) {
         return next.format(SettingsCopies.SHOWN_TIME);
      }

      return SResources.getString(this.settings.getBoolean("copyOnClose") ? "copies.onClose" : this.settings.getBoolean("copyOnOpen") ? "copies.onOpen" : "p.none");
   }

   private void select(Copy copy) {
      int index = this.copies.indexOf(copy);
      if (index >= 0) {
         this.table.setSelection(index);
         this.table.showSelection();
      }

      this.selectionChanged();
   }

   private List<Copy> getSelection() {
      return Arrays.stream(this.table.getSelection()).map(item -> (Copy)item.getData()).toList();
   }

   private void selectionChanged() {
      List<Copy> selection = this.getSelection();
      this.timeline.setSelection(selection);
      this.restoreButton.setEnabled(selection.size() == 1);
      this.deleteButton.setEnabled(!selection.isEmpty());
   }

   private void makeCopy() {
      Copy copy = null;

      try {
         copy = this.settings.makeManualCopy();
      } catch (IOException exception) {
         this.showProblem("copies.makeProblem", "copies.problemText", exception);
      }

      this.refreshCopies(copy);
   }

   private void showProblem(String headingKey, String textKey, IOException exception) {
      exception.printStackTrace();
      NoticeDialog.openProblem(this.table.getShell(), SResources.getString(headingKey), this.settings.getCopyFolder().getPath(), SResources.getString(textKey));
   }

   private void restore() {
      Copy copy = this.getSelection().get(0);
      QuestionDialog dialog = new QuestionDialog(
         this.table.getShell(),
         HeaderDialog.Tone.WARNING,
         DialogIcon.CLOCK,
         SResources.getString("copies.restoreQuestion"),
         copy.kind().getText() + ", " + copy.getShownTime(),
         SResources.getString("copies.restoreAccept")
      );
      if (dialog.withText(SResources.getString("copies.restoreText")).withCancel("b.cancel").ask()) {
         try {
            this.settings.restore(copy.file());
            Shell shell = this.table.getShell();
            Shell mainShell = (Shell)shell.getParent();
            shell.close();
            // When this window has finished.
            mainShell.getDisplay().asyncExec(() -> Sancho.restart(mainShell));
         } catch (IOException exception) {
            this.showProblem("copies.restoreProblem", "copies.restoreProblemText", exception);
         }
      }
   }

   private void delete() {
      List<Copy> selection = this.getSelection();
      String question = selection.size() == 1 ? SResources.getString("copies.deleteQuestion") : HeaderDialog.format("copies.deleteSeveral", String.valueOf(selection.size()));
      String info = selection.size() == 1 ? selection.get(0).kind().getText() + ", " + selection.get(0).getShownTime() : "";
      ConfirmDialog dialog = new ConfirmDialog(this.table.getShell(), DialogIcon.DELETE, question, info, "b.delete");
      if (dialog.withText(SResources.getString("copies.deleteText")).ask()) {
         selection.forEach(copy -> copy.file().delete());
         this.refreshCopies(null);
      }
   }

   private void openFolder() {
      List<Copy> selection = this.getSelection();
      File folder = selection.isEmpty() ? this.settings.getCopyFolder() : selection.get(0).file().getParentFile();
      Program.launch(folder.getPath());
   }

   protected void save() {
      super.save();
      List<Copy> selection = new ArrayList<>(this.getSelection());
      this.refreshCopies(selection.isEmpty() ? null : selection.get(0));
   }
}
