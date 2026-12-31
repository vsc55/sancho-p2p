package sancho.view.utility.dialogs;

import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabFolderRenderer;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;

/** The tabs of the windows with a header: they continue it, and a line below the text marks the selected one. */
public class UnderlineTabRenderer extends CTabFolderRenderer {
   private static final int LINE_HEIGHT = 3;
   private static final int VERTICAL_MARGIN = 8;
   private final Color background;
   private final Color foreground;

   private UnderlineTabRenderer(CTabFolder tabFolder) {
      super(tabFolder);
      this.background = tabFolder.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND);
      this.foreground = tabFolder.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND);
   }

   public static CTabFolder createTabFolder(Composite parent) {
      CTabFolder tabFolder = new CTabFolder(parent, SWT.FLAT | SWT.TOP);
      tabFolder.setRenderer(new UnderlineTabRenderer(tabFolder));
      // Without a fixed height, the folder calculates it too late for the size of a window that depends on its content.
      GC gc = new GC(tabFolder);
      gc.setFont(getBoldFont());
      tabFolder.setTabHeight(gc.getFontMetrics().getHeight() + VERTICAL_MARGIN * 2 + LINE_HEIGHT);
      gc.dispose();
      tabFolder.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
      return tabFolder;
   }

   private static Font getBoldFont() {
      return JFaceResources.getFontRegistry().getBold(JFaceResources.DIALOG_FONT);
   }

   // With the bold font also for the other tabs, so that they do not move when the selection changes.
   protected Point computeSize(int part, int state, GC gc, int wHint, int hHint) {
      if (part < 0) {
         return super.computeSize(part, state, gc, wHint, hHint);
      }

      gc.setFont(getBoldFont());
      Point size = gc.textExtent(this.parent.getItem(part).getText(), SWT.DRAW_MNEMONIC);
      return new Point(size.x + HeaderDialog.MARGIN * 2, size.y + VERTICAL_MARGIN * 2 + LINE_HEIGHT);
   }

   // The pages use all the space below the tabs.
   protected Rectangle computeTrim(int part, int state, int x, int y, int width, int height) {
      if (part == PART_BODY) {
         int tabHeight = this.parent.getTabHeight() + 1;
         return new Rectangle(x, y - tabHeight, width, height + tabHeight);
      } else {
         return part == PART_HEADER || part == PART_BORDER ? new Rectangle(x, y, width, height) : super.computeTrim(part, state, x, y, width, height);
      }
   }

   protected void draw(int part, int state, Rectangle bounds, GC gc) {
      if (part == PART_HEADER) {
         gc.setBackground(this.background);
         gc.fillRectangle(bounds.x, bounds.y, bounds.width, this.parent.getTabHeight());
         gc.setBackground(HeaderDialog.mix(this.foreground, this.background, 18));
         gc.fillRectangle(bounds.x, bounds.y + this.parent.getTabHeight(), bounds.width, 1);
      } else if (part >= 0) {
         this.drawItem(this.parent.getItem(part), (state & SWT.SELECTED) != 0, bounds, gc);
      } else if (part != PART_BORDER && part != PART_BODY) {
         super.draw(part, state, bounds, gc);
      }
   }

   private void drawItem(CTabItem item, boolean selected, Rectangle bounds, GC gc) {
      gc.setFont(selected ? getBoldFont() : JFaceResources.getDialogFont());
      Point size = gc.textExtent(item.getText(), SWT.DRAW_MNEMONIC);
      int x = bounds.x + (bounds.width - size.x) / 2;
      int y = bounds.y + VERTICAL_MARGIN;
      gc.setForeground(selected ? this.foreground : HeaderDialog.mix(this.foreground, this.background, 70));
      gc.drawText(item.getText(), x, y, SWT.DRAW_TRANSPARENT | SWT.DRAW_MNEMONIC);
      if (selected) {
         gc.setBackground(HeaderDialog.Tone.NORMAL.getColor(this.background));
         gc.fillRectangle(x, bounds.y + bounds.height - LINE_HEIGHT, size.x, LINE_HEIGHT);
         if (this.parent.isFocusControl()) {
            gc.drawFocus(x - 3, y - 2, size.x + 6, size.y + 4);
         }
      }
   }
}
