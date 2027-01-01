package sancho.view.status;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.MenuItem;
import org.eclipse.swt.widgets.TableItem;
import sancho.view.MainWindow;
import sancho.view.utility.SResources;

/** The notices of the status bar. The whole text of a long one is in its tool tip, and can be copied. */
class NoticesTable extends StatusTable {
   private static final int TEXT_COLUMN = 1;
   private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT, FormatStyle.MEDIUM)
      .withLocale(SResources.getLocale());

   NoticesTable(Composite parent) {
      super(parent, SWT.MULTI);
      this.createColumn("status.time", SWT.LEFT, 18);
      this.createColumn("status.notice", SWT.LEFT, 82);
      this.table.addListener(SWT.MouseMove, event -> this.showToolTip(new Point(event.x, event.y)));
      Menu menu = new Menu(this.table);
      MenuItem copyItem = new MenuItem(menu, SWT.PUSH);
      copyItem.setText(SResources.getString("mi.copy"));
      copyItem.setImage(SResources.getImage("copy"));
      copyItem.addListener(SWT.Selection, event -> this.copySelection());
      menu.addListener(SWT.Show, event -> copyItem.setEnabled(this.table.getSelectionCount() > 0));
      this.table.setMenu(menu);
   }

   void refresh(List<NoticeHistory.Entry> entries) {
      int added = entries.size() - this.table.getItemCount();
      int[] selection = this.table.getSelectionIndices();
      this.setRowCount(entries.size());

      for (int i = 0; i < entries.size(); i++) {
         NoticeHistory.Entry entry = entries.get(i);
         setRow(this.table.getItem(i), SResources.getImage("info"), this.timeFormatter.format(entry.time()), entry.text());
      }

      // The new ones are above, so what was selected is now lower.
      if (added > 0 && selection.length > 0) {
         this.table.deselectAll();
         this.table.select(Arrays.stream(selection).map(index -> index + added).toArray());
      }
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
            .map(item -> item.getText(0) + "  " + item.getText(TEXT_COLUMN))
            .collect(Collectors.joining(System.lineSeparator()))
      );
   }
}
