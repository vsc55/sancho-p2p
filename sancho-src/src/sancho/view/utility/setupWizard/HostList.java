package sancho.view.utility.setupWizard;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;

/** The connections, with two lines for each one: its name and, below it, its address. There is always a selected one. */
class HostList {
   private static final int WIDTH = 270;
   private static final int VISIBLE_HOSTS = 5;
   private static final int ICON_SIZE = 16;
   private static final int ICON_MARGIN = 12;
   private static final int VERTICAL_MARGIN = 6;
   private static final String SEPARATOR = " \u00b7 ";
   private static final String ELLIPSIS = "...";
   private final List<HostObject> hosts;
   private final Table table;
   private final int lineHeight;
   private int selectedIndex;

   HostList(Composite parent, List<HostObject> hosts, IntConsumer listener) {
      this.hosts = hosts;
      this.table = new Table(parent, SWT.SINGLE | SWT.FULL_SELECTION | SWT.V_SCROLL);
      GC gc = new GC(this.table);
      gc.setFont(getFont(true));
      this.lineHeight = gc.getFontMetrics().getHeight();
      gc.dispose();
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.widthHint = WIDTH;
      gridData.heightHint = VISIBLE_HOSTS * this.getRowHeight();
      this.table.setLayoutData(gridData);
      TableColumn column = new TableColumn(this.table, SWT.NONE);
      this.table.addListener(SWT.Resize, event -> column.setWidth(this.table.getClientArea().width));
      this.table.addListener(SWT.MeasureItem, event -> event.height = Math.max(event.height, this.getRowHeight()));
      this.table.addListener(SWT.EraseItem, event -> event.detail &= ~SWT.FOREGROUND);
      this.table.addListener(SWT.PaintItem, this::paint);
      this.table.addListener(SWT.MouseMove, event -> this.updateToolTip(new Point(event.x, event.y)));
      this.table.addListener(SWT.MouseUp, event -> this.keepSelection());
      this.table.addListener(SWT.Selection, event -> {
         int index = this.table.getSelectionIndex();
         this.keepSelection();
         if (index >= 0 && index != this.selectedIndex) {
            listener.accept(index);
         }
      });
   }

   void select(int index) {
      this.selectedIndex = index;
      this.update();
      this.table.setSelection(index);
   }

   // After any change in the connections.
   void update() {
      while (this.table.getItemCount() > this.hosts.size()) {
         this.table.remove(this.table.getItemCount() - 1);
      }

      while (this.table.getItemCount() < this.hosts.size()) {
         new TableItem(this.table, SWT.NONE);
      }

      for (int i = 0; i < this.hosts.size(); i++) {
         // The text is not painted: it is for the screen readers.
         String text = this.getName(i) + ", " + this.getDetails(i);
         if (!this.table.getItem(i).getText().equals(text)) {
            this.table.getItem(i).setText(text);
         }
      }
   }

   // A click below the last connection, or with Ctrl, would leave none selected.
   private void keepSelection() {
      if (this.table.getSelectionIndex() < 0) {
         this.table.setSelection(this.selectedIndex);
      }
   }

   private String getName(int index) {
      HostObject host = this.hosts.get(index);
      String name = host.description.isEmpty() ? host.hostname : host.description;
      return name.isEmpty() ? host.getAddress() : name;
   }

   private String getDetails(int index) {
      HostObject host = this.hosts.get(index);
      List<String> details = new ArrayList<>(List.of(host.getAddress()));
      if (index == 0 && this.hosts.size() > 1) {
         details.add(SResources.getString("hm.isDefault"));
      }

      if (host.use_ssh) {
         details.add(SResources.getString("hm.throughTunnel"));
      }

      return String.join(SEPARATOR, details);
   }

   private int getRowHeight() {
      return this.lineHeight * 2 + VERTICAL_MARGIN * 2;
   }

   private static Font getFont(boolean bold) {
      return bold ? JFaceResources.getFontRegistry().getBold(JFaceResources.DIALOG_FONT) : JFaceResources.getDialogFont();
   }

   private int getTextWidth() {
      return this.table.getClientArea().width - ICON_MARGIN * 3 - ICON_SIZE;
   }

   private void paint(Event event) {
      int index = this.table.indexOf((TableItem)event.item);
      if (index < 0 || index >= this.hosts.size()) {
         return;
      }

      GC gc = event.gc;
      Color background = this.table.getBackground();
      Color foreground = gc.getForeground();
      // Some systems paint the selected row with a strong color and a light text, and then all has to be light.
      boolean normal = foreground.equals(this.table.getForeground());
      Rectangle bounds = ((TableItem)event.item).getBounds(0);
      int x = bounds.x + ICON_MARGIN;
      Color iconColor = normal ? HeaderDialog.Tone.NORMAL.getColor(background) : foreground;
      DialogIcon.SERVER.draw(gc, x, bounds.y + (bounds.height - ICON_SIZE) / 2, ICON_SIZE, iconColor, 2);
      x += ICON_SIZE + ICON_MARGIN;
      int y = bounds.y + (bounds.height - this.lineHeight * 2) / 2;
      gc.setForeground(foreground);
      gc.setFont(getFont(index == this.selectedIndex));
      gc.drawText(shorten(gc, this.getName(index), this.getTextWidth()), x, y, SWT.DRAW_TRANSPARENT);
      gc.setFont(getFont(false));
      gc.setForeground(normal ? HeaderDialog.mix(foreground, background, 65) : foreground);
      gc.drawText(shorten(gc, this.getDetails(index), this.getTextWidth()), x, y + this.lineHeight, SWT.DRAW_TRANSPARENT);
   }

   private static String shorten(GC gc, String text, int width) {
      String shortened = text;

      for (int length = text.length() - 1; length > 0 && gc.textExtent(shortened).x > width; length--) {
         shortened = text.substring(0, length) + ELLIPSIS;
      }

      return shortened;
   }

   // The whole text of a connection that does not fit.
   private void updateToolTip(Point point) {
      TableItem item = this.table.getItem(point);
      String toolTip = null;
      if (item != null) {
         int index = this.table.indexOf(item);
         GC gc = new GC(this.table);
         gc.setFont(getFont(true));
         boolean fits = gc.textExtent(this.getName(index)).x <= this.getTextWidth();
         gc.setFont(getFont(false));
         fits &= gc.textExtent(this.getDetails(index)).x <= this.getTextWidth();
         gc.dispose();
         toolTip = fits ? null : this.getName(index) + "\n" + this.getDetails(index);
      }

      if (toolTip == null ? this.table.getToolTipText() != null : !toolTip.equals(this.table.getToolTipText())) {
         this.table.setToolTipText(toolTip);
      }
   }
}
