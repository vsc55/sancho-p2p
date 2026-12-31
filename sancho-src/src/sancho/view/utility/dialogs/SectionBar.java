package sancho.view.utility.dialogs;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.accessibility.ACC;
import org.eclipse.swt.accessibility.AccessibleAdapter;
import org.eclipse.swt.accessibility.AccessibleControlAdapter;
import org.eclipse.swt.accessibility.AccessibleControlEvent;
import org.eclipse.swt.accessibility.AccessibleEvent;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;

/** A row of round buttons, of which one is selected, to divide a tab in sections. The arrow keys also change it. */
public class SectionBar extends Canvas {
   private static final int HORIZONTAL_PADDING = 14;
   private static final int VERTICAL_PADDING = 5;
   private static final int GAP = 6;
   private final List<String> titles = new ArrayList<>();
   private final IntConsumer selectionListener;
   private int selection;

   public SectionBar(Composite parent, IntConsumer selectionListener) {
      super(parent, SWT.DOUBLE_BUFFERED);
      this.selectionListener = selectionListener;
      this.addListener(SWT.Paint, event -> this.paint(event.gc));
      this.addListener(SWT.MouseDown, this::mouseDown);
      this.addListener(SWT.MouseMove, event -> this.setCursor(this.indexOf(event.x, event.y) < 0 ? null : this.getDisplay().getSystemCursor(SWT.CURSOR_HAND)));
      this.addListener(SWT.KeyDown, this::keyDown);
      // A canvas with a key listener keeps the Tab key, unless it says that it does not want it.
      this.addListener(SWT.Traverse, event -> event.doit = event.detail != SWT.TRAVERSE_ARROW_NEXT && event.detail != SWT.TRAVERSE_ARROW_PREVIOUS);
      this.addListener(SWT.FocusIn, event -> this.redraw());
      this.addListener(SWT.FocusOut, event -> this.redraw());
      this.addAccessibility();
   }

   public void addSection(String title) {
      this.titles.add(title);
   }

   public int getSelection() {
      return this.selection;
   }

   public void select(int index) {
      if (index >= 0 && index < this.titles.size() && index != this.selection) {
         this.selection = index;
         this.redraw();
         this.getAccessible().setFocus(index);
         this.selectionListener.accept(index);
      }
   }

   public Point computeSize(int widthHint, int heightHint, boolean changed) {
      this.checkWidget();
      Rectangle last = this.titles.isEmpty() ? new Rectangle(0, 0, 0, 0) : this.getSectionBounds(this.titles.size() - 1);
      return new Point(widthHint == SWT.DEFAULT ? last.x + last.width : widthHint, heightHint == SWT.DEFAULT ? last.height : heightHint);
   }

   private static Font getBoldFont() {
      return JFaceResources.getFontRegistry().getBold(JFaceResources.DIALOG_FONT);
   }

   // With the bold font for all, so that they do not move when the selection changes.
   private Rectangle getSectionBounds(int index) {
      GC gc = new GC(this);
      gc.setFont(getBoldFont());
      int x = 0;
      Point size = gc.textExtent(this.titles.get(0));

      for (int i = 0; i < index; i++) {
         x += size.x + 2 * HORIZONTAL_PADDING + GAP;
         size = gc.textExtent(this.titles.get(i + 1));
      }

      gc.dispose();
      return new Rectangle(x, 0, size.x + 2 * HORIZONTAL_PADDING, size.y + 2 * VERTICAL_PADDING);
   }

   private int indexOf(int x, int y) {
      for (int i = 0; i < this.titles.size(); i++) {
         if (this.getSectionBounds(i).contains(x, y)) {
            return i;
         }
      }

      return -1;
   }

   private void paint(GC gc) {
      Color foreground = this.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND);
      Color background = this.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND);
      gc.setAntialias(SWT.ON);

      for (int i = 0; i < this.titles.size(); i++) {
         boolean selected = i == this.selection;
         Rectangle bounds = this.getSectionBounds(i);
         Color accent = HeaderDialog.Tone.NORMAL.getColor(background);
         gc.setBackground(selected ? accent : background);
         gc.fillRoundRectangle(bounds.x, bounds.y, bounds.width - 1, bounds.height - 1, bounds.height, bounds.height);
         gc.setForeground(selected ? accent : HeaderDialog.mix(foreground, background, 30));
         gc.drawRoundRectangle(bounds.x, bounds.y, bounds.width - 1, bounds.height - 1, bounds.height, bounds.height);
         gc.setFont(selected ? getBoldFont() : JFaceResources.getDialogFont());
         gc.setForeground(selected ? background : foreground);
         Point size = gc.textExtent(this.titles.get(i));
         gc.drawText(this.titles.get(i), bounds.x + (bounds.width - size.x) / 2, bounds.y + VERTICAL_PADDING, true);
         if (selected && this.isFocusControl()) {
            gc.setLineStyle(SWT.LINE_DOT);
            gc.drawRoundRectangle(bounds.x + 3, bounds.y + 3, bounds.width - 7, bounds.height - 7, bounds.height - 6, bounds.height - 6);
            gc.setLineStyle(SWT.LINE_SOLID);
         }
      }
   }

   private void mouseDown(Event event) {
      int index = this.indexOf(event.x, event.y);
      if (event.button == 1 && index >= 0) {
         this.setFocus();
         this.select(index);
      }
   }

   private void keyDown(Event event) {
      if (event.keyCode == SWT.ARROW_RIGHT) {
         this.select(this.selection + 1);
      } else if (event.keyCode == SWT.ARROW_LEFT) {
         this.select(this.selection - 1);
      }
   }

   // For the screen readers, they are tabs.
   private void addAccessibility() {
      this.getAccessible().addAccessibleListener(new AccessibleAdapter() {
         public void getName(AccessibleEvent event) {
            if (event.childID >= 0 && event.childID < SectionBar.this.titles.size()) {
               event.result = SectionBar.this.titles.get(event.childID);
            }
         }
      });
      this.getAccessible().addAccessibleControlListener(new AccessibleControlAdapter() {
         public void getChildCount(AccessibleControlEvent event) {
            event.detail = SectionBar.this.titles.size();
         }

         public void getChildren(AccessibleControlEvent event) {
            Object[] children = new Object[SectionBar.this.titles.size()];

            for (int i = 0; i < children.length; i++) {
               children[i] = i;
            }

            event.children = children;
         }

         public void getRole(AccessibleControlEvent event) {
            event.detail = event.childID == ACC.CHILDID_SELF ? ACC.ROLE_TABFOLDER : ACC.ROLE_TABITEM;
         }

         public void getState(AccessibleControlEvent event) {
            event.detail = ACC.STATE_NORMAL;
            if (event.childID >= 0) {
               event.detail = ACC.STATE_SELECTABLE | (event.childID == SectionBar.this.selection ? ACC.STATE_SELECTED : 0);
            }
         }

         public void getSelection(AccessibleControlEvent event) {
            event.childID = SectionBar.this.selection;
         }

         public void getFocus(AccessibleControlEvent event) {
            event.childID = SectionBar.this.isFocusControl() ? SectionBar.this.selection : ACC.CHILDID_NONE;
         }

         public void getChildAtPoint(AccessibleControlEvent event) {
            Point point = SectionBar.this.toControl(event.x, event.y);
            int index = SectionBar.this.indexOf(point.x, point.y);
            event.childID = index < 0 ? ACC.CHILDID_SELF : index;
         }

         public void getLocation(AccessibleControlEvent event) {
            Rectangle bounds = event.childID >= 0 ? SectionBar.this.getSectionBounds(event.childID) : SectionBar.this.getClientArea();
            Point location = SectionBar.this.toDisplay(bounds.x, bounds.y);
            event.x = location.x;
            event.y = location.y;
            event.width = bounds.width;
            event.height = bounds.height;
         }
      });
   }
}
