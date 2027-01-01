package sancho.view.status;

import org.eclipse.jface.layout.TableColumnLayout;
import org.eclipse.jface.viewers.ColumnPixelData;
import org.eclipse.jface.viewers.ColumnWeightData;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Scrollable;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import sancho.view.utility.SResources;

/** A table whose columns share its width. Only what changes is written, so that it does not flicker. */
abstract class StatusTable {
   private static final int MINIMUM_ROWS = 4;
   private static final int MINIMUM_WIDTH = 480;
   private static final int IMAGE_WIDTH = 20;
   private static final int CELL_MARGINS = 16;
   private static final int ROUNDING = 2;
   protected final Table table;
   // With a display scaling the widths are rounded, and together they could be wider than the table.
   private final TableColumnLayout layout = new TableColumnLayout() {
      protected void setColumnWidths(Scrollable scrollable, int[] widths) {
         widths[widths.length - 1] -= ROUNDING;
         super.setColumnWidths(scrollable, widths);
      }
   };

   protected StatusTable(Composite parent) {
      this(parent, SWT.SINGLE);
   }

   protected StatusTable(Composite parent, int style) {
      Composite area = new Composite(parent, SWT.NONE);
      area.setLayout(this.layout);
      this.table = new Table(area, SWT.BORDER | SWT.FULL_SELECTION | SWT.V_SCROLL | style);
      this.table.setHeaderVisible(true);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.widthHint = MINIMUM_WIDTH;
      gridData.heightHint = this.table.getHeaderHeight() + MINIMUM_ROWS * this.table.getItemHeight() + 2 * this.table.getBorderWidth();
      area.setLayoutData(gridData);
   }

   protected TableColumn createColumn(String textKey, int alignment, int weight) {
      TableColumn column = new TableColumn(this.table, alignment);
      column.setText(SResources.getString(textKey));
      this.layout.setColumnData(column, new ColumnWeightData(weight, 60));
      return column;
   }

   // As wide as the widest of the texts that it can have.
   protected TableColumn createFixedColumn(String textKey, boolean hasImage, String... texts) {
      TableColumn column = new TableColumn(this.table, SWT.LEFT);
      column.setText(SResources.getString(textKey));
      GC gc = new GC(this.table);
      // The arrow of the sorted column is above its text.
      int width = gc.textExtent(column.getText()).x;
      for (String text : texts) {
         width = Math.max(width, gc.textExtent(text).x + (hasImage ? IMAGE_WIDTH : 0));
      }

      gc.dispose();
      this.layout.setColumnData(column, new ColumnPixelData(width + CELL_MARGINS));
      return column;
   }

   protected void setRowCount(int count) {
      if (this.table.getItemCount() != count) {
         this.table.setItemCount(count);
         // The scroll bar that comes or goes changes the width of the columns.
         this.table.getParent().layout(true);
      }
   }

   protected static void setRow(TableItem item, Image image, String... texts) {
      if (item.getImage() != image) {
         item.setImage(image);
      }

      for (int i = 0; i < texts.length; i++) {
         if (!item.getText(i).equals(texts[i])) {
            item.setText(i, texts[i]);
         }
      }
   }
}
