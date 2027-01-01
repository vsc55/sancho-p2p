package sancho.view.status;

import org.eclipse.jface.resource.FontDescriptor;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.FontMetrics;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;

/** A box with a big number: a name with its icon, the value with its unit, a bar if there is a maximum, and a small text. */
public class StatusTile {
   private static final String NO_VALUE = "-";
   private static final int METER_HEIGHT = 6;
   private static final int VALUE_FONT_PERCENT = 200;
   private final Composite composite;
   private final Composite valueRow;
   private final Label valueLabel;
   private final Label unitLabel;
   private final Canvas meter;
   private final Label detailLabel;
   private float fraction = -1;

   public StatusTile(Composite parent, DialogIcon icon, Color color, String name) {
      Color background = parent.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND);
      Color foreground = parent.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND);
      Color gray = HeaderDialog.mix(foreground, background, 65);
      this.composite = new Composite(parent, SWT.NONE);
      this.composite.setLayout(WidgetFactory.createGridLayout(1, 12, 10, 0, 4, false));
      this.composite.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
      this.composite.setBackground(background);
      this.composite.setBackgroundMode(SWT.INHERIT_DEFAULT);
      addBorder(this.composite, HeaderDialog.mix(foreground, background, 22));
      Composite nameRow = this.createRow();
      ((GridData)icon.createCanvas(nameRow, 16, color).getLayoutData()).verticalAlignment = SWT.CENTER;
      this.createLabel(nameRow, gray).setText(HeaderDialog.escape(name));
      this.valueRow = this.createRow();
      this.valueLabel = this.createLabel(this.valueRow, foreground);
      Font valueFont = createValueFont(parent);
      this.valueLabel.setFont(valueFont);
      this.valueLabel.addDisposeListener(event -> valueFont.dispose());
      // On the same line as the value, which is bigger.
      Composite unitCell = new Composite(this.valueRow, SWT.NONE);
      GridLayout unitLayout = WidgetFactory.createGridLayout(1, 0, 0, 0, 0, false);
      unitLayout.marginBottom = Math.max(0, getDescent(this.valueLabel) - getDescent(this.composite));
      unitCell.setLayout(unitLayout);
      unitCell.setLayoutData(new GridData(SWT.BEGINNING, SWT.END, false, false));
      this.unitLabel = this.createLabel(unitCell, gray);
      this.meter = new Canvas(this.composite, SWT.NO_FOCUS | SWT.DOUBLE_BUFFERED);
      this.meter.setLayoutData(WidgetFactory.createGridData(GridData.FILL_HORIZONTAL, 10, METER_HEIGHT));
      Color track = HeaderDialog.mix(foreground, background, 16);
      this.meter.addPaintListener(event -> {
         if (this.fraction >= 0) {
            Point size = this.meter.getSize();
            event.gc.setBackground(track);
            event.gc.fillRectangle(0, 0, size.x, size.y);
            event.gc.setBackground(color);
            event.gc.fillRectangle(0, 0, Math.round(size.x * Math.min(1, this.fraction)), size.y);
         }
      });
      this.detailLabel = this.createLabel(this.composite, gray);
      this.detailLabel.setLayoutData(WidgetFactory.createGridData(GridData.FILL_HORIZONTAL, 10, SWT.DEFAULT));
      this.clear();
   }

   public static void addBorder(Composite composite, Color color) {
      composite.addPaintListener(event -> {
         Point size = composite.getSize();
         event.gc.setForeground(color);
         event.gc.drawRectangle(0, 0, size.x - 1, size.y - 1);
      });
   }

   private static Font createValueFont(Composite parent) {
      FontDescriptor descriptor = FontDescriptor.createFrom(JFaceResources.getDefaultFont());
      int height = descriptor.getFontData()[0].getHeight();
      return descriptor.setHeight(height * VALUE_FONT_PERCENT / 100).setStyle(SWT.BOLD).createFont(parent.getDisplay());
   }

   private static int getDescent(Control control) {
      GC gc = new GC(control);
      gc.setFont(control.getFont());
      FontMetrics metrics = gc.getFontMetrics();
      gc.dispose();
      return metrics.getDescent();
   }

   private Composite createRow() {
      Composite row = new Composite(this.composite, SWT.NONE);
      row.setLayout(WidgetFactory.createGridLayout(2, 0, 0, 6, 0, false));
      row.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      return row;
   }

   private Label createLabel(Composite parent, Color color) {
      Label label = new Label(parent, SWT.NONE);
      label.setForeground(color);
      return label;
   }

   public void clear() {
      this.setValue(NO_VALUE, "", "");
      this.setMeter(-1);
   }

   public void setValue(String value, String unit, String detail) {
      if (setText(this.valueLabel, value) | setText(this.unitLabel, unit)) {
         this.valueRow.layout(true, true);
      }

      setText(this.detailLabel, detail);
      this.detailLabel.setToolTipText(detail.isEmpty() ? null : HeaderDialog.escape(detail));
   }

   private static boolean setText(Label label, String text) {
      String escaped = HeaderDialog.escape(text);
      if (label.getText().equals(escaped)) {
         return false;
      }

      label.setText(escaped);
      return true;
   }

   // From 0 to 1, or -1 to not have it.
   public void setMeter(float fraction) {
      if (this.fraction != fraction) {
         this.fraction = fraction;
         this.meter.redraw();
      }
   }
}
