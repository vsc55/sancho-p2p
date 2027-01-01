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
   private static final int ICON_SIZE = 16;
   private static final int ICON_GAP = 5;
   // The tabs with an icon are closer, except for the first one, which is in line with the page.
   private static final int ICON_TAB_MARGIN = 10;
   private static final String ICON_KEY = "icon";
   private final Color background;
   private final Color foreground;

   private UnderlineTabRenderer(CTabFolder tabFolder, Color background) {
      super(tabFolder);
      this.background = background;
      this.foreground = tabFolder.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND);
   }

   public static CTabFolder createTabFolder(Composite parent) {
      return createTabFolder(parent, parent.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND));
   }

   public static CTabFolder createTabFolder(Composite parent, Color background) {
      CTabFolder tabFolder = new CTabFolder(parent, SWT.FLAT | SWT.TOP);
      tabFolder.setRenderer(new UnderlineTabRenderer(tabFolder, background));
      // Without a fixed height, the folder calculates it too late for the size of a window that depends on its content.
      GC gc = new GC(tabFolder);
      gc.setFont(getBoldFont());
      tabFolder.setTabHeight(gc.getFontMetrics().getHeight() + VERTICAL_MARGIN * 2 + LINE_HEIGHT);
      gc.dispose();
      tabFolder.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
      return tabFolder;
   }

   // The image of the item, if it has one, is a mark after the text.
   public static void setIcon(CTabItem item, DialogIcon icon) {
      item.setData(ICON_KEY, icon);
   }

   private int getLeftMargin(CTabItem item) {
      return item.getData(ICON_KEY) == null || this.parent.indexOf(item) == 0 ? HeaderDialog.MARGIN : ICON_TAB_MARGIN;
   }

   private static int getMarkWidth(CTabItem item) {
      return item.getData(ICON_KEY) == null || item.getImage() == null ? 0 : ICON_GAP + item.getImage().getBounds().width;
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
      CTabItem item = this.parent.getItem(part);
      Point size = gc.textExtent(item.getText(), SWT.DRAW_MNEMONIC);
      int margins = this.getLeftMargin(item) + (item.getData(ICON_KEY) == null ? HeaderDialog.MARGIN : ICON_SIZE + ICON_GAP + ICON_TAB_MARGIN);
      return new Point(size.x + margins + getMarkWidth(item), size.y + VERTICAL_MARGIN * 2 + LINE_HEIGHT);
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
      Color accent = HeaderDialog.Tone.NORMAL.getColor(this.background);
      Color color = selected ? this.foreground : HeaderDialog.mix(this.foreground, this.background, 70);
      int x = bounds.x + (bounds.width - size.x) / 2;
      int y = bounds.y + VERTICAL_MARGIN;
      int lineX = x;
      DialogIcon icon = (DialogIcon)item.getData(ICON_KEY);
      if (icon != null) {
         lineX = bounds.x + this.getLeftMargin(item);
         x = lineX + ICON_SIZE + ICON_GAP;
         icon.draw(gc, lineX, y + (size.y - ICON_SIZE) / 2, ICON_SIZE, selected ? accent : color, 2);
      }

      gc.setForeground(color);
      gc.drawText(item.getText(), x, y, SWT.DRAW_TRANSPARENT | SWT.DRAW_MNEMONIC);
      int right = x + size.x + getMarkWidth(item);
      if (right > x + size.x) {
         Rectangle mark = item.getImage().getBounds();
         gc.drawImage(item.getImage(), right - mark.width, y + (size.y - mark.height) / 2);
      }

      if (selected) {
         gc.setBackground(accent);
         gc.fillRectangle(lineX, bounds.y + bounds.height - LINE_HEIGHT, right - lineX, LINE_HEIGHT);
         if (this.parent.isFocusControl()) {
            gc.drawFocus(lineX - 3, y - 2, right - lineX + 6, size.y + 4);
         }
      }
   }
}
