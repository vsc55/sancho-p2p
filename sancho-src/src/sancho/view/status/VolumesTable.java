package sancho.view.status;

import java.util.List;
import java.util.Map;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.TableItem;
import sancho.model.mldonkey.CoreInfo.Folder;
import sancho.model.mldonkey.CoreInfo.Volume;
import sancho.utility.SwissArmy;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.HeaderDialog;

/** The disks of the core, with a bar for how full each one is, and below it the folders that it has. */
class VolumesTable extends StatusTable {
   private static final int BAR_COLUMN = 2;
   private static final int FREE_COLUMN = 4;
   private static final int BAR_HEIGHT = 6;
   private static final int CELL_MARGIN = 6;
   private static final Color BLUE = new Color(new RGB(31, 111, 191));
   private static final Color AMBER = new Color(new RGB(184, 116, 0));
   private static final String FOLDER_INDENT = "      ";
   private static final Map<String, String> USE_KEYS = Map.of(
      "core/ini files", "status.use.settings",
      "temp/downloading", "status.use.downloading",
      "shared (incoming_files)", "status.use.files",
      "shared (incoming_directories)", "status.use.folders"
   );

   VolumesTable(Composite parent) {
      super(parent);
      this.createColumn("status.volume", SWT.LEFT, 29);
      this.createColumn("status.use", SWT.LEFT, 27);
      this.createColumn("status.occupied", SWT.LEFT, 20);
      this.createColumn("status.used", SWT.RIGHT, 12);
      this.createColumn("status.free", SWT.RIGHT, 12);
      this.table.addListener(SWT.PaintItem, this::paintBar);
   }

   // Null if it is not known.
   void refresh(List<Volume> volumes) {
      List<Volume> shown = volumes == null ? List.of() : volumes;
      this.setRowCount(shown.stream().mapToInt(volume -> 1 + volume.folders().size()).sum());
      int row = 0;

      for (int i = 0; i < shown.size(); i++) {
         Volume volume = shown.get(i);
         TableItem item = this.table.getItem(row++);
         setRow(
            item,
            SResources.getImage("volume"),
            HeaderDialog.format("status.volumeNumber", String.valueOf(i + 1)),
            "",
            "",
            getSize(volume.used()),
            getSize(volume.free())
         );
         item.setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DEFAULT_FONT));
         item.setForeground(FREE_COLUMN, volume.isLow() ? HeaderDialog.Tone.WARNING.getColor(this.table.getBackground()) : null);
         item.setImage(FREE_COLUMN, volume.isLow() ? SResources.getImage("warning") : null);
         item.setData(volume);

         for (Folder folder : volume.folders()) {
            item = this.table.getItem(row++);
            setRow(item, null, FOLDER_INDENT + folder.path(), getUse(folder.use()), "", "", "");
            item.setFont(null);
            item.setForeground(FREE_COLUMN, null);
            item.setImage(FREE_COLUMN, null);
            item.setData(null);
         }
      }

      this.table.redraw();
   }

   private static String getSize(long bytes) {
      return bytes < 0 ? "-" : SwissArmy.calcStringSize(bytes);
   }

   private static String getUse(String use) {
      if (USE_KEYS.containsKey(use)) {
         return SResources.getString(USE_KEYS.get(use));
      } else if (use.startsWith("shared (")) {
         return SResources.getString("status.use.shared");
      } else {
         return use.endsWith("MLDONKEY_TEMP") ? SResources.getString("status.use.temporary") : use;
      }
   }

   private void paintBar(Event event) {
      Volume volume = (Volume)event.item.getData();
      if (event.index != BAR_COLUMN || volume == null || !volume.isKnown()) {
         return;
      }

      GC gc = event.gc;
      Rectangle cell = ((TableItem)event.item).getBounds(BAR_COLUMN);
      int occupied = 100 - volume.percentFree();
      String text = occupied + " %";
      gc.setFont(this.table.getFont());
      Point size = gc.textExtent(text);
      int textWidth = gc.textExtent("100 %").x;
      int width = cell.width - textWidth - CELL_MARGIN * 3;
      int y = cell.y + (cell.height - BAR_HEIGHT) / 2;
      gc.drawText(text, cell.x + cell.width - CELL_MARGIN - size.x, cell.y + (cell.height - size.y) / 2, true);
      if (width > 0) {
         gc.setBackground(HeaderDialog.mix(this.table.getForeground(), this.table.getBackground(), 16));
         gc.fillRectangle(cell.x + CELL_MARGIN, y, width, BAR_HEIGHT);
         gc.setBackground(volume.isLow() ? AMBER : BLUE);
         gc.fillRectangle(cell.x + CELL_MARGIN, y, Math.round(width * occupied / 100F), BAR_HEIGHT);
      }
   }
}
