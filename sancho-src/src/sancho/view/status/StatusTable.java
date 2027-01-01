package sancho.view.status;

import org.eclipse.jface.layout.TableColumnLayout;
import org.eclipse.jface.viewers.ColumnWeightData;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import sancho.view.utility.SResources;

/** A table whose columns share its width. Only what changes is written, so that it does not flicker. */
abstract class StatusTable {
   private static final int MINIMUM_ROWS = 4;
   private static final int MINIMUM_WIDTH = 480;
   protected final Table table;
   private final TableColumnLayout layout = new TableColumnLayout();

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

   protected void createColumn(String textKey, int alignment, int weight) {
      TableColumn column = new TableColumn(this.table, alignment);
      column.setText(SResources.getString(textKey));
      this.layout.setColumnData(column, new ColumnWeightData(weight, 60));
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
