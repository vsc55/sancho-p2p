package sancho.view.status;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;

/** A table with a row for each item, that a click in the header of a column sorts. The next click turns it round. */
abstract class SortedStatusTable<T> extends StatusTable {
   private List<T> items = List.of();
   // Null while they are in the order that they came.
   private Comparator<T> comparator;

   protected SortedStatusTable(Composite parent, int style) {
      super(parent, style);
   }

   protected abstract void showItem(TableItem row, T item);

   protected void sortWith(TableColumn column, Comparator<T> columnComparator) {
      column.addListener(SWT.Selection, event -> {
         boolean up = this.table.getSortColumn() != column || this.table.getSortDirection() == SWT.DOWN;
         this.setOrder(column, columnComparator, up);
         this.showItems();
      });
   }

   protected void setOrder(TableColumn column, Comparator<T> columnComparator, boolean up) {
      this.comparator = up ? columnComparator : columnComparator.reversed();
      this.table.setSortColumn(column);
      this.table.setSortDirection(up ? SWT.UP : SWT.DOWN);
   }

   protected void setItems(List<T> newItems) {
      this.items = newItems;
      this.showItems();
   }

   private void showItems() {
      List<T> sorted = this.comparator == null ? this.items : this.items.stream().sorted(this.comparator).toList();
      Set<Object> selected = new HashSet<>();
      for (TableItem row : this.table.getSelection()) {
         selected.add(row.getData());
      }

      this.setRowCount(sorted.size());
      for (int i = 0; i < sorted.size(); i++) {
         TableItem row = this.table.getItem(i);
         row.setData(sorted.get(i));
         this.showItem(row, sorted.get(i));
      }

      // The same ones, although they are in other rows now.
      if (!selected.isEmpty()) {
         this.table.deselectAll();
         for (int i = 0; i < sorted.size(); i++) {
            if (selected.contains(sorted.get(i))) {
               this.table.select(i);
            }
         }
      }
   }
}
