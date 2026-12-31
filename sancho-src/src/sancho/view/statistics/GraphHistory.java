package sancho.view.statistics;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.ScrollBar;
import org.eclipse.swt.widgets.Shell;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.ConfirmDialog;
import sancho.view.utility.dialogs.DetailDialog;
import sancho.view.utility.dialogs.DialogIcon;

/** The maximum and the average speed of each hour since Sancho started, as bars. */
public class GraphHistory extends DetailDialog {
   private static final int HOUR = 3600000;
   private static final int HOUR_WIDTH = 78;
   private static final int BAR_WIDTH = 30;
   private static final int GAP = 6;
   private final GraphData graph;
   private final Color backgroundColor = PreferenceLoader.loadColor("graphBackgroundColor");
   private final Color textColor = PreferenceLoader.loadColor("graphTextColor");
   private final Color maxColor;
   private final Color avgColor;
   private Canvas canvas;
   private Button clearButton;

   public GraphHistory(GraphData graph) {
      super(null, SResources.getString("graph.hourlyHistory"), 760, true);
      this.graph = graph;
      this.avgColor = PreferenceLoader.loadColor("graph" + graph.getGraphName() + "Color1");
      this.maxColor = PreferenceLoader.loadColor("graph" + graph.getGraphName() + "Color2");
      this.setHeader(DialogIcon.LEVEL, format("dlg.graph.heading", graph.getTitle()), SResources.getString("dlg.graph.info"));
      this.setShellStyle(SWT.SHELL_TRIM);
      this.setBlockOnOpen(false);
      this.rememberBounds("graphHistoryWindowBounds");
   }

   // Asks before it forgets the hours of a graph. True if they were forgotten.
   static boolean askToClear(Shell shell, GraphData graph) {
      ConfirmDialog dialog = new ConfirmDialog(
         shell, DialogIcon.DELETE, format("dlg.graph.question", graph.getTitle()), SResources.getString("dlg.graph.consequence"), "b.delete"
      );
      boolean accepted = dialog.ask();
      if (accepted) {
         graph.clearHistory();
      }

      return accepted;
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      this.canvas = new Canvas(composite, SWT.H_SCROLL | SWT.DOUBLE_BUFFERED | SWT.NO_BACKGROUND);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.widthHint = 100;
      gridData.heightHint = 260;
      this.canvas.setLayoutData(gridData);
      this.canvas.addListener(SWT.Resize, event -> this.updateScrollBar());
      this.canvas.addListener(SWT.Paint, event -> this.paint(event.gc));
      this.canvas.getHorizontalBar().addListener(SWT.Selection, event -> this.canvas.redraw());
      Composite legend = new Composite(composite, SWT.NONE);
      legend.setLayout(WidgetFactory.createGridLayout(4, 0, 0, 6, 0, false));
      this.createLegend(legend, this.maxColor, "dlg.graph.max", 0);
      this.createLegend(legend, this.avgColor, "dlg.graph.avg", 14);
      return composite;
   }

   private void createLegend(Composite legend, Color color, String labelKey, int indent) {
      Canvas square = new Canvas(legend, SWT.NO_FOCUS);
      square.setBackground(color);
      GridData gridData = new GridData(SWT.BEGINNING, SWT.CENTER, false, false);
      gridData.widthHint = 14;
      gridData.heightHint = 14;
      gridData.horizontalIndent = indent;
      square.setLayoutData(gridData);
      new Label(legend, SWT.NONE).setText(SResources.getString(labelKey));
   }

   protected void createButtonBarStart(Composite row) {
      this.clearButton = this.createStartButton(row, "dlg.history.delete", () -> {
         if (askToClear(this.getShell(), this.graph)) {
            this.updateScrollBar();
            this.canvas.redraw();
            this.getButton(IDialogConstants.CANCEL_ID).setFocus();
            this.clearButton.setEnabled(false);
         }
      });
      this.clearButton.setEnabled(this.getHourCount() > 0);
   }

   private int getHourCount() {
      return this.graph.getMaxList().size();
   }

   // It shows the last hours first.
   private void updateScrollBar() {
      ScrollBar scrollBar = this.canvas.getHorizontalBar();
      int visible = Math.max(1, this.canvas.getClientArea().width / HOUR_WIDTH);
      int count = this.getHourCount();
      scrollBar.setVisible(count > visible);
      scrollBar.setValues(Math.max(0, count - visible), 0, Math.max(1, count), Math.min(visible, Math.max(1, count)), 1, visible);
   }

   private void paint(GC gc) {
      Point size = new Point(this.canvas.getClientArea().width, this.canvas.getClientArea().height);
      gc.setBackground(this.backgroundColor);
      gc.fillRectangle(0, 0, size.x, size.y);
      gc.setForeground(this.textColor);
      int count = this.getHourCount();
      if (count == 0) {
         gc.drawText(SResources.getString("graph.noHistory"), 12, 12, true);
         return;
      }

      int lineHeight = gc.getFontMetrics().getHeight();
      int bottom = size.y - lineHeight - 2 * GAP;
      int maximum = 1;

      for (int i = 0; i < count; i++) {
         maximum = Math.max(maximum, this.graph.getMaxList().getQuick(i));
      }

      double scale = Math.max(0, bottom - lineHeight - 2 * GAP) / (double)maximum;
      DateTimeFormatter formatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(SResources.getLocale()).withZone(ZoneId.systemDefault());
      int first = count * HOUR_WIDTH > size.x ? this.canvas.getHorizontalBar().getSelection() : 0;

      for (int i = first; i < count && (i - first) * HOUR_WIDTH < size.x; i++) {
         int x = (i - first) * HOUR_WIDTH + GAP;
         this.paintBar(gc, x, bottom, this.graph.getMaxList().getQuick(i), scale, this.maxColor);
         this.paintBar(gc, x + BAR_WIDTH + 2, bottom, this.graph.getAvgList().getQuick(i), scale, this.avgColor);
         // The hour is the one when it started.
         String hour = formatter.format(Instant.ofEpochMilli(this.graph.getLastHourTime() - (long)(count - i) * HOUR));
         gc.drawText(hour, x + BAR_WIDTH + 1 - gc.textExtent(hour).x / 2, bottom + GAP, true);
      }
   }

   private void paintBar(GC gc, int x, int bottom, int value, double scale, Color color) {
      int height = (int)(value * scale);
      gc.setBackground(color);
      gc.fillRectangle(x, bottom - height, BAR_WIDTH, height);
      // The values of the graph are hundredths of KB/s.
      String text = value >= 10000 ? String.valueOf(value / 100) : String.format(SResources.getLocale(), "%.1f", value / 100.0);
      gc.drawText(text, x + (BAR_WIDTH - gc.textExtent(text).x) / 2, bottom - height - gc.getFontMetrics().getHeight() - 1, true);
   }
}
