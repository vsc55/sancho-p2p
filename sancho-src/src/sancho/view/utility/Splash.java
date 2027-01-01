package sancho.view.utility;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import sancho.utility.VersionInfo;
import sancho.view.MainWindow;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.dialogs.DialogIcon;

/** The start window: what Sancho is doing, and an icon for the connection and for each tab, green when it is ready. */
public class Splash {
   private static final int WIDTH = 500;
   private static final int BANNER_HEIGHT = 120;
   private static final int STEPS_HEIGHT = 58;
   private static final int TEXT_HEIGHT = 40;
   private static final int HEIGHT = BANNER_HEIGHT + STEPS_HEIGHT + TEXT_HEIGHT;
   private static final int MARGIN = 20;
   private static final int ICON_SIZE = 26;
   private static final float ICON_LINE_WIDTH = 1.8F;
   private static final Color STEPS_COLOR = new Color(244, 246, 245);
   private static final Color LINE_COLOR = new Color(208, 213, 210);
   private static final Color WAITING_COLOR = new Color(184, 189, 193);
   private static final Color TEXT_COLOR = new Color(70, 76, 84);
   private static final int STEP_COUNT = MainWindow.ALL_TAB_IDS.length + 1;
   private static final boolean[] ready = new boolean[STEP_COUNT];
   private static Shell shell = null;
   private static Canvas canvas;
   private static Display display;
   private static String text = "";

   public Splash(Display parentDisplay) {
      display = parentDisplay;
      if (PreferenceLoader.loadBoolean("splashScreen")) {
         createContents(display);
      }
   }

   private static void createContents(Display parentDisplay) {
      boolean isWin32 = VersionInfo.getSWTPlatform().equals("win32");
      shell = new Shell(parentDisplay, SWT.NO_TRIM | SWT.ON_TOP | SWT.NO_BACKGROUND | (isWin32 ? SWT.TOOL : 0));
      shell.setLayout(new FillLayout());
      canvas = new Canvas(shell, SWT.DOUBLE_BUFFERED | SWT.NO_FOCUS);
      canvas.addPaintListener(event -> paint(event.gc));
      Rectangle monitorBounds = parentDisplay.getPrimaryMonitor().getBounds();
      shell.setBounds(monitorBounds.x + (monitorBounds.width - WIDTH) / 2, monitorBounds.y + (monitorBounds.height - HEIGHT) / 2, WIDTH, HEIGHT);
      shell.open();
      shell.update();
   }

   private static void paint(GC gc) {
      Banner.draw(gc, new Rectangle(0, 0, WIDTH, HEIGHT - STEPS_HEIGHT - TEXT_HEIGHT));
      gc.setBackground(Banner.BACKGROUND);
      gc.fillRectangle(0, HEIGHT - TEXT_HEIGHT, WIDTH, TEXT_HEIGHT);
      gc.setBackground(STEPS_COLOR);
      gc.fillRectangle(0, BANNER_HEIGHT, WIDTH, STEPS_HEIGHT);
      gc.setForeground(LINE_COLOR);
      gc.setLineWidth(1);
      gc.drawLine(0, BANNER_HEIGHT, WIDTH, BANNER_HEIGHT);
      gc.drawLine(0, BANNER_HEIGHT + STEPS_HEIGHT, WIDTH, BANNER_HEIGHT + STEPS_HEIGHT);
      gc.drawRectangle(0, 0, WIDTH - 1, HEIGHT - 1);
      gc.setForeground(TEXT_COLOR);
      gc.drawText(text, MARGIN, HEIGHT - (TEXT_HEIGHT + gc.getFontMetrics().getHeight()) / 2, true);
      int stepWidth = (WIDTH - 2 * MARGIN) / STEP_COUNT;

      for (int i = 0; i < STEP_COUNT; i++) {
         DialogIcon icon = i == 0 ? DialogIcon.PLUG : InterfaceIcons.getTabIcon(MainWindow.ALL_TAB_IDS[i - 1]);
         int x = MARGIN + i * stepWidth + (stepWidth - ICON_SIZE) / 2;
         icon.draw(gc, x, BANNER_HEIGHT + (STEPS_HEIGHT - ICON_SIZE) / 2, ICON_SIZE, ready[i] ? Banner.GREEN : WAITING_COLOR, ICON_LINE_WIDTH);
      }
   }

   public static void updateText(String key) {
      updateText(key, "");
   }

   public static void updateText(String key, String suffix) {
      updateText(key, suffix, -1);
   }

   public static void updateText(String key, String suffix, int step) {
      if (shell != null) {
         text = SResources.getString(key) + suffix + "...";
         if (step >= 0 && step < ready.length) {
            ready[step] = true;
         }

         canvas.redraw();
         canvas.update();
         display.readAndDispatch();
      }
   }

   public static void dispose() {
      if (shell != null) {
         shell.dispose();
         shell = null;
         canvas = null;
         display = null;
      }
   }

   public static void setVisible(boolean visible) {
      if (shell != null) {
         shell.setVisible(visible);
      }
   }
}
