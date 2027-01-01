package sancho.view.utility;

import java.util.List;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.PaletteData;
import org.eclipse.swt.graphics.RGB;
import sancho.view.utility.dialogs.DialogIcon;

/**
 * The picture of a network for the tables, the tabs and the status bar: its line icon with the color of the network, and a
 * mark with the state of its servers. It is calculated for each display scaling, so it is always sharp.
 */
public class NetworkIcon {
   private static final int SIZE = 16;
   // These are in the square of 24 of DialogIcon.
   private static final float LINE_WIDTH = 2.3F;
   private static final float MARK_CENTER = 17.5F;
   private static final float MARK_RADIUS = 6;
   private static final float MARK_GAP = 1.5F;
   private static final float MARK_LINE_WIDTH = 2.4F;
   private static final RGB WHITE = new RGB(255, 255, 255);
   private static final RGB DISABLED = new RGB(176, 176, 176);

   /** What the mark says. The names are the ones of the keys of the pictures. */
   public enum State {
      CONNECTED(null),
      DISCONNECTED(new RGB(204, 32, 32), new float[]{14.6F, 17.5F, 20.4F, 17.5F}),
      BADCONNECT(new RGB(214, 137, 0), new float[]{17.5F, 14.2F, 17.5F, 17.8F}, new float[]{17.5F, 20.7F, 17.5F, 20.8F}),
      DISABLED(null);

      private final RGB color;
      private final List<float[]> sign;

      State(RGB color, float[]... sign) {
         this.color = color;
         this.sign = List.of(sign);
      }
   }

   private NetworkIcon() {
   }

   static ImageDescriptor createDescriptor(DialogIcon icon, RGB color, State state) {
      return ImageDescriptor.createFromImageDataProvider(zoom -> createImageData(icon, color, state, Math.round(SIZE * zoom / 100F)));
   }

   private static ImageData createImageData(DialogIcon icon, RGB color, State state, int size) {
      ImageData imageData = new ImageData(size, size, 24, new PaletteData(0xFF0000, 0xFF00, 0xFF));
      imageData.alphaData = new byte[size * size];
      List<float[]> lines = icon.getLines();
      float scale = size / DialogIcon.GRID;
      RGB lineColor = state == State.DISABLED ? DISABLED : color;

      for (int y = 0; y < size; y++) {
         for (int x = 0; x < size; x++) {
            float centerX = (x + 0.5F) / scale;
            float centerY = (y + 0.5F) / scale;
            float alpha = getCoverage(getDistance(lines, centerX, centerY) - LINE_WIDTH / 2, scale);
            RGB pixel = lineColor;
            if (state.color != null) {
               float toMark = (float)Math.hypot(centerX - MARK_CENTER, centerY - MARK_CENTER) - MARK_RADIUS;
               float mark = getCoverage(toMark, scale);
               float sign = getCoverage(getDistance(state.sign, centerX, centerY) - MARK_LINE_WIDTH / 2, scale);
               alpha *= 1 - getCoverage(toMark - MARK_GAP, scale);
               if (mark > 0) {
                  alpha = mark;
                  pixel = mix(state.color, WHITE, sign);
               }
            }

            imageData.setPixel(x, y, imageData.palette.getPixel(pixel));
            imageData.setAlpha(x, y, Math.round(alpha * 255));
         }
      }

      return imageData;
   }

   // How much of a pixel is inside, from the distance of its center to the border (negative inside).
   private static float getCoverage(float distance, float scale) {
      return Math.max(0, Math.min(1, 0.5F - distance * scale));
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

   private static RGB mix(RGB color, RGB over, float amount) {
      return new RGB(
         Math.round(color.red + (over.red - color.red) * amount),
         Math.round(color.green + (over.green - color.green) * amount),
         Math.round(color.blue + (over.blue - color.blue) * amount)
      );
   }
}
