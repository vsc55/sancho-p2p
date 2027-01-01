package sancho.view.utility;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.LineAttributes;
import org.eclipse.swt.graphics.Path;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.graphics.Transform;

/**
 * The logo of Sancho with its name, for the start window and the one of Help, About. The name keeps the lettering of the
 * original pictures, drawn as lines. It has its own white background, also with a dark theme.
 */
public class Banner {
   static final Color BACKGROUND = new Color(255, 255, 255);
   static final Color GREEN = new Color(31, 122, 61);
   private static final Color NAME_COLOR = new Color(58, 64, 72);
   private static final String MOTTO = "connecting everyone";
   private static final int LOGO_SIZE = 64;
   private static final int GAP = 20;
   private static final int MOTTO_GAP = 9;
   // The measures of the original lettering.
   private static final int NAME_WIDTH = 381;
   private static final int NAME_HEIGHT = 21;
   private static final int NAME_LINE_WIDTH = 4;
   private static final float NAME_SCALE = 0.85F;
   // Each line is a list of points (x and y). The letters are joined at the bottom.
   private static final int[][] NAME = {
      {21, 0, 0, 0, 0, 11, 21, 11, 21, 21},
      {0, 21, 72, 21, 72, 0, 93, 0, 93, 21, 144, 21, 144, 0, 165, 0, 165, 21, 216, 21, 216, 0, 237, 0},
      {72, 11, 93, 11},
      {216, 21, 288, 21, 288, 0},
      {288, 11, 309, 11},
      {309, 0, 309, 21, 381, 21, 381, 0, 360, 0, 360, 21}
   };

   private Banner() {
   }

   public static void draw(GC gc, Rectangle area) {
      gc.setBackground(BACKGROUND);
      gc.fillRectangle(area);
      int nameWidth = Math.round(NAME_WIDTH * NAME_SCALE);
      int nameHeight = Math.round(NAME_HEIGHT * NAME_SCALE);
      int x = area.x + (area.width - LOGO_SIZE - GAP - nameWidth) / 2;
      int logoY = area.y + (area.height - LOGO_SIZE) / 2;
      Image logo = SResources.getImage("ProgramIcon-128");
      Rectangle logoBounds = logo.getBounds();
      gc.setInterpolation(SWT.HIGH);
      gc.drawImage(logo, 0, 0, logoBounds.width, logoBounds.height, x, logoY, LOGO_SIZE, LOGO_SIZE);
      x += LOGO_SIZE + GAP;
      Point mottoSize = gc.textExtent(MOTTO);
      int nameY = area.y + (area.height - nameHeight - MOTTO_GAP - mottoSize.y) / 2;
      drawName(gc, x, nameY);
      gc.setForeground(GREEN);
      gc.drawText(MOTTO, x + nameWidth - mottoSize.x, nameY + nameHeight + MOTTO_GAP, true);
   }

   private static void drawName(GC gc, int x, int y) {
      Transform original = new Transform(gc.getDevice());
      Transform scaled = new Transform(gc.getDevice());
      Path path = new Path(gc.getDevice());

      try {
         for (int[] line : NAME) {
            path.moveTo(line[0], line[1]);

            for (int i = 2; i < line.length; i += 2) {
               path.lineTo(line[i], line[i + 1]);
            }
         }

         gc.getTransform(original);
         gc.getTransform(scaled);
         scaled.translate(x, y);
         scaled.scale(NAME_SCALE, NAME_SCALE);
         gc.setTransform(scaled);
         gc.setAntialias(SWT.ON);
         gc.setForeground(NAME_COLOR);
         gc.setLineAttributes(new LineAttributes(NAME_LINE_WIDTH, SWT.CAP_SQUARE, SWT.JOIN_MITER));
         gc.drawPath(path);
         gc.setTransform(original);
      } finally {
         path.dispose();
         scaled.dispose();
         original.dispose();
      }
   }
}
