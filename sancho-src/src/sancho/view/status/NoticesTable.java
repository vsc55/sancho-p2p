package sancho.view.status;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.MenuItem;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.swt.widgets.Text;
import sancho.core.NoticeType;
import sancho.view.MainWindow;
import sancho.view.status.NoticeHistory.Entry;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.HeaderDialog;

/** The notices of the status bar, with a filter. The whole text of a long one is in its tool tip, and can be copied. */
class NoticesTable extends SortedStatusTable<Entry> {
   private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
   private static final int TEXT_COLUMN = 2;
   private final Text filterText;
   private final Combo typeCombo;
   private List<Entry> entries = List.of();

   NoticesTable(Composite parent) {
      super(parent, SWT.MULTI);
      String[] typeNames = Arrays.stream(NoticeType.values()).map(NoticesTable::getTypeName).toArray(String[]::new);
      TableColumn typeColumn = this.createFixedColumn("status.type", true, typeNames);
      TableColumn timeColumn = this.createFixedColumn("status.time", false, "00/00/0000 00:00:00");
      TableColumn textColumn = this.createColumn("status.notice", SWT.LEFT, 1);
      this.sortWith(typeColumn, Comparator.comparing(Entry::type));
      this.sortWith(timeColumn, Comparator.comparing(Entry::time));
      this.sortWith(textColumn, Comparator.comparing(Entry::text, String.CASE_INSENSITIVE_ORDER));
      this.setOrder(timeColumn, Comparator.comparing(Entry::time), false);
      this.table.addListener(SWT.MouseMove, event -> this.showToolTip(new Point(event.x, event.y)));
      this.createMenu();

      Composite filterRow = new Composite(parent, SWT.NONE);
      GridLayout gridLayout = WidgetFactory.createGridLayout(3, 0, 0, 10, 0, false);
      gridLayout.marginBottom = 8;
      filterRow.setLayout(gridLayout);
      filterRow.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      filterRow.moveAbove(null);
      new Label(filterRow, SWT.NONE).setText(HeaderDialog.getLabelText("status.filter"));
      this.filterText = new Text(filterRow, SWT.BORDER | SWT.SEARCH | SWT.ICON_CANCEL);
      this.filterText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      this.filterText.addListener(SWT.Modify, event -> this.filter());
      this.typeCombo = new Combo(filterRow, SWT.READ_ONLY);
      this.typeCombo.add(SResources.getString("status.allTypes"));
      Arrays.stream(typeNames).forEach(this.typeCombo::add);
      this.typeCombo.select(0);
      this.typeCombo.addListener(SWT.Selection, event -> this.filter());
   }

   private void createMenu() {
      Menu menu = new Menu(this.table);
      MenuItem copyItem = new MenuItem(menu, SWT.PUSH);
      copyItem.setText(SResources.getString("mi.copy"));
      copyItem.setImage(SResources.getImage("copy"));
      copyItem.addListener(SWT.Selection, event -> this.copySelection());
      menu.addListener(SWT.Show, event -> copyItem.setEnabled(this.table.getSelectionCount() > 0));
      this.table.setMenu(menu);
   }

   private static String getTypeName(NoticeType type) {
      return SResources.getString(type.getTextKey());
   }

   void refresh(List<Entry> newEntries) {
      this.entries = newEntries;
      this.filter();
   }

   private void filter() {
      String searched = this.filterText.getText().trim().toLowerCase(Locale.ROOT);
      // The first one is for all.
      int type = this.typeCombo.getSelectionIndex() - 1;
      this.setItems(
         this.entries.stream()
            .filter(entry -> type < 0 || entry.type().ordinal() == type)
            .filter(entry -> (TIME_FORMAT.format(entry.time()) + " " + entry.text()).toLowerCase(Locale.ROOT).contains(searched))
            .toList()
      );
   }

   protected void showItem(TableItem row, Entry entry) {
      setRow(row, SResources.getImage(entry.type().getImageName()), getTypeName(entry.type()), TIME_FORMAT.format(entry.time()), entry.text());
   }

   private void showToolTip(Point point) {
      TableItem item = this.table.getItem(point);
      String text = item == null ? null : item.getText(TEXT_COLUMN).replace("&", "&&");
      if (text == null ? this.table.getToolTipText() != null : !text.equals(this.table.getToolTipText())) {
         this.table.setToolTipText(text);
      }
   }

   private void copySelection() {
      MainWindow.copyToClipboard(
         Arrays.stream(this.table.getSelection())
            .map(item -> item.getText(1) + "  " + item.getText(0) + "  " + item.getText(TEXT_COLUMN))
            .collect(Collectors.joining(System.lineSeparator()))
      );
   }
}
