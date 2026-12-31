package sancho.view.utility.dialogs;

import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.jface.window.ToolTip;
import org.eclipse.swt.SWT;
import org.eclipse.swt.accessibility.ACC;
import org.eclipse.swt.accessibility.AccessibleAdapter;
import org.eclipse.swt.accessibility.AccessibleControlAdapter;
import org.eclipse.swt.accessibility.AccessibleControlEvent;
import org.eclipse.swt.accessibility.AccessibleEvent;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Label;
import sancho.view.utility.WidgetFactory;

/**
 * An "i" next to an option, with more help about it, such as examples. The help shows with the pointer over it, with a
 * click, or with the space key.
 */
public class InfoButton extends Canvas {
   private static final int SIZE = 18;
   private static final int ICON_SIZE = 14;
   private static final int HELP_WIDTH = 400;
   private final String help;
   private final HelpToolTip toolTip;

   public InfoButton(Composite parent, String help) {
      super(parent, SWT.DOUBLE_BUFFERED);
      this.help = help;
      this.toolTip = new HelpToolTip();
      this.setCursor(this.getDisplay().getSystemCursor(SWT.CURSOR_HAND));
      this.addListener(SWT.Paint, event -> this.paint(event.gc));
      this.addListener(SWT.MouseUp, event -> this.showHelp());
      this.addListener(SWT.KeyDown, this::keyDown);
      this.addListener(SWT.Traverse, this::traverse);
      this.addListener(SWT.FocusIn, event -> this.redraw());
      this.addListener(SWT.FocusOut, event -> {
         this.toolTip.hide();
         this.redraw();
      });
      this.getAccessible().addAccessibleListener(new AccessibleAdapter() {
         public void getName(AccessibleEvent event) {
            event.result = InfoButton.this.help;
         }
      });
      this.getAccessible().addAccessibleControlListener(new AccessibleControlAdapter() {
         public void getRole(AccessibleControlEvent event) {
            event.detail = ACC.ROLE_PUSHBUTTON;
         }
      });
   }

   public String getHelp() {
      return this.help;
   }

   public Point computeSize(int widthHint, int heightHint, boolean changed) {
      return new Point(SIZE, SIZE);
   }

   public void showHelp() {
      this.toolTip.show(new Point(0, SIZE));
   }

   private void keyDown(Event event) {
      if (event.character == ' ') {
         this.showHelp();
      }
   }

   private void traverse(Event event) {
      // The first Esc only hides the help, it does not close the window.
      event.doit = event.detail != SWT.TRAVERSE_ESCAPE || !this.toolTip.visible;
      if (!event.doit) {
         this.toolTip.hide();
      }
   }

   private void paint(GC gc) {
      Color color = HeaderDialog.Tone.NORMAL.getColor(this.getBackground());
      int margin = (SIZE - ICON_SIZE) / 2;
      DialogIcon.INFO.draw(gc, margin, margin, ICON_SIZE, color, 2);
      if (this.isFocusControl()) {
         gc.drawFocus(0, 0, SIZE, SIZE);
      }
   }

   private class HelpToolTip extends ToolTip {
      private boolean visible;

      HelpToolTip() {
         super(InfoButton.this, ToolTip.NO_RECREATE, false);
         this.setPopupDelay(200);
         this.setHideDelay(0);
      }

      // Below the button, or above it if it does not fit, wherever the pointer is.
      public Point getLocation(Point tipSize, Event event) {
         Point location = InfoButton.this.toDisplay(0, SIZE + 2);
         Rectangle screen = InfoButton.this.getMonitor().getClientArea();
         if (location.y + tipSize.y > screen.y + screen.height) {
            location.y = Math.min(InfoButton.this.toDisplay(0, -2).y, screen.y + screen.height) - tipSize.y;
         }

         return location;
      }

      protected void afterHideToolTip(Event event) {
         super.afterHideToolTip(event);
         this.visible = false;
      }

      protected Composite createToolTipContentArea(Event event, Composite parent) {
         this.visible = true;
         Color background = parent.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND);
         Composite area = new Composite(parent, SWT.NONE);
         area.setBackground(background);
         area.setLayout(WidgetFactory.createGridLayout(1, 12, 10, 0, 0, false));
         Label label = new Label(area, SWT.WRAP);
         label.setFont(JFaceResources.getDialogFont());
         label.setBackground(background);
         label.setForeground(parent.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND));
         label.setText(HeaderDialog.escape(InfoButton.this.help));
         GridData gridData = new GridData();
         gridData.widthHint = Math.min(HELP_WIDTH, label.computeSize(SWT.DEFAULT, SWT.DEFAULT).x);
         label.setLayoutData(gridData);
         return area;
      }
   }
}
