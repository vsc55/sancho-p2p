package sancho.view.utility;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.PaletteData;
import org.eclipse.swt.graphics.RGB;
import sancho.view.utility.dialogs.DialogIcon;

/**
 * A picture made with the line icons of the windows, for the places that need a picture: tables, menus, tabs and tool
 * bars. Each call adds something over what there is already. It is calculated for each display scaling, so it is always
 * sharp. All the measures are in the square of 24 of {@link DialogIcon}.
 */
final class LineIcon {
   private static final float CENTER = DialogIcon.GRID / 2;
   private static final float LINE_WIDTH = 2.3F;
   private static final float MARK_CENTER = 17.5F;
   private static final float MARK_RADIUS = 6;
   private static final float MARK_GAP = 1.5F;
   private static final float MARK_LINE_WIDTH = 2.4F;
   private static final float MARK_SCALE = 0.42F;
   private static final RGB WHITE = new RGB(255, 255, 255);

   private final int size;
   private final List<Layer> layers = new ArrayList<>();

   // The gap is a transparent border that separates it from what is under.
   private record Layer(List<float[]> lines, RGB color, float lineWidth, boolean filled, float gap) {
      private float getDistance(float x, float y) {
         return this.filled && isInside(this.lines, x, y) ? -CENTER : LineIcon.getDistance(this.lines, x, y) - this.lineWidth / 2;
      }
   }

   LineIcon(int size) {
      this.size = size;
   }

   LineIcon draw(DialogIcon icon, RGB color) {
      return this.draw(icon, color, LINE_WIDTH);
   }

   LineIcon draw(DialogIcon icon, RGB color, float lineWidth) {
      return this.add(icon.getLines(), color, lineWidth, false, 0);
   }

   LineIcon fill(DialogIcon icon, RGB color) {
      return this.add(icon.getLines(), color, LINE_WIDTH, true, 0);
   }

   LineIcon line(float x1, float y1, float x2, float y2, RGB color, float lineWidth) {
      return this.add(List.of(new float[]{x1, y1, x2, y2}), color, lineWidth, false, 0);
   }

   LineIcon dot(RGB color, float radius) {
      return this.add(getPoint(CENTER), color, 2 * radius, false, 0);
   }

   // A circle with a white sign, at the bottom right.
   LineIcon mark(DialogIcon sign, RGB color) {
      this.add(getPoint(MARK_CENTER), color, 2 * MARK_RADIUS, false, MARK_GAP);
      return this.add(getSmallLines(sign, MARK_SCALE), WHITE, MARK_LINE_WIDTH, false, 0);
   }

   // The shape itself is the mark, without a circle.
   LineIcon filledMark(DialogIcon icon, RGB color) {
      return this.add(getSmallLines(icon, 0.5F), color, 1.5F, true, MARK_GAP);
   }

   ImageDescriptor createDescriptor() {
      return ImageDescriptor.createFromImageDataProvider(zoom -> this.createImageData(Math.round(this.size * zoom / 100F)));
   }

   private LineIcon add(List<float[]> lines, RGB color, float lineWidth, boolean filled, float gap) {
      this.layers.add(new Layer(lines, color, lineWidth, filled, gap));
      return this;
   }

   private ImageData createImageData(int pixels) {
      ImageData imageData = new ImageData(pixels, pixels, 24, new PaletteData(0xFF0000, 0xFF00, 0xFF));
      imageData.alphaData = new byte[pixels * pixels];
      float scale = pixels / DialogIcon.GRID;

      for (int y = 0; y < pixels; y++) {
         for (int x = 0; x < pixels; x++) {
            this.paintPixel(imageData, x, y, scale);
         }
      }

      return imageData;
   }

   private void paintPixel(ImageData imageData, int x, int y, float scale) {
      float alpha = 0;
      float red = 0;
      float green = 0;
      float blue = 0;

      for (Layer layer : this.layers) {
         float distance = layer.getDistance((x + 0.5F) / scale, (y + 0.5F) / scale);
         float coverage = getCoverage(distance, scale);
         float under = 1 - (layer.gap > 0 ? getCoverage(distance - layer.gap, scale) : coverage);
         alpha = alpha * under + coverage;
         red = red * under + layer.color.red * coverage;
         green = green * under + layer.color.green * coverage;
         blue = blue * under + layer.color.blue * coverage;
      }

      if (alpha > 0) {
         RGB color = new RGB(toByte(red / alpha), toByte(green / alpha), toByte(blue / alpha));
         imageData.setPixel(x, y, imageData.palette.getPixel(color));
         imageData.setAlpha(x, y, toByte(alpha * 255));
      }
   }

   private static int toByte(float value) {
      return Math.max(0, Math.min(255, Math.round(value)));
   }

   // How much of a pixel is inside, from the distance of its center to the border (negative inside).
   private static float getCoverage(float distance, float scale) {
      return Math.max(0, Math.min(1, 0.5F - distance * scale));
   }

   private static List<float[]> getPoint(float center) {
      return List.of(new float[]{center, center, center, center});
   }

   private static List<float[]> getSmallLines(DialogIcon icon, float scale) {
      List<float[]> lines = icon.getLines();

      for (float[] line : lines) {
         for (int i = 0; i < line.length; i++) {
            line[i] = MARK_CENTER + (line[i] - CENTER) * scale;
         }
      }

      return lines;
   }

   private static float getDistance(List<float[]> lines, float x, float y) {
      double distance = Double.MAX_VALUE;

      for (float[] line : lines) {
         float width = line[2] - line[0];
         float height = line[3] - line[1];
         float length = width * width + height * height;
         float position = length == 0 ? 0 : Math.max(0, Math.min(1, ((x - line[0]) * width + (y - line[1]) * height) / length));
         distance = Math.min(distance, Math.hypot(x - line[0] - position * width, y - line[1] - position * height));
      }

      return (float)distance;
   }

   // A point is inside when a line from it to the right crosses the border an odd number of times.
   private static boolean isInside(List<float[]> lines, float x, float y) {
      boolean inside = false;

      for (float[] line : lines) {
         if (line[1] > y != line[3] > y && x < line[0] + (y - line[1]) * (line[2] - line[0]) / (line[3] - line[1])) {
            inside = !inside;
         }
      }

      return inside;
   }
}
