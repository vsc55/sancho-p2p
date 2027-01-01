package sancho.view.utility;

import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.jface.resource.ImageRegistry;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.RGB;
import sancho.view.utility.dialogs.DialogIcon;

/**
 * The icon of Sancho: a green arrow that goes down and a red one that goes up. It is drawn for each size and display
 * scaling. The files of the installers and the documentation are made with it too: see tools/MakeIcons.java.
 */
public final class ProgramIcon {
   private static final String KEY = "ProgramIcon-";
   private static final int[] WINDOW_SIZES = {16, 32, 48, 128};
   private static final int WINDOWS_TRAY_SIZE = 16;
   private static final int LINUX_TRAY_SIZE = 22;
   static final int BANNER_SIZE = 64;
   private static final float LINE_WIDTH = 3.5F;
   private static final RGB GREEN = new RGB(46, 158, 83);
   private static final RGB RED = new RGB(220, 59, 52);
   // The points (x and y) of the green arrow, in the square of 24 of DialogIcon. The red one is the same, turned around.
   private static final float[] SHAFT = {18.4F, 3.1F, 11.6F, 3.1F, 7.05F, 7.65F, 7.05F, 13.4F};
   private static final float[] HEAD = {2.7F, 8.9F, 7.05F, 13.4F, 11.4F, 8.9F};

   private ProgramIcon() {
   }

   static void register(ImageRegistry registry) {
      for (int size : WINDOW_SIZES) {
         registry.put(KEY + size, createDescriptor(size));
      }

      registry.put(KEY + LINUX_TRAY_SIZE, createDescriptor(LINUX_TRAY_SIZE));
      registry.put(KEY + BANNER_SIZE, createDescriptor(BANNER_SIZE));
   }

   /** The same icon with several sizes: the system takes the best one for the title, the task bar and the list of windows. */
   public static Image[] getWindowImages() {
      Image[] images = new Image[WINDOW_SIZES.length];

      for (int i = 0; i < images.length; i++) {
         images[i] = getImage(WINDOW_SIZES[i]);
      }

      return images;
   }

   public static Image getTrayImage(boolean linux) {
      return getImage(linux ? LINUX_TRAY_SIZE : WINDOWS_TRAY_SIZE);
   }

   static Image getImage(int size) {
      return SResources.getImage(KEY + size);
   }

   public static ImageData createImageData(int pixels) {
      LineIcon icon = new LineIcon(pixels);
      addArrow(icon, GREEN, false);
      addArrow(icon, RED, true);
      return icon.createImageData(pixels);
   }

   private static ImageDescriptor createDescriptor(int size) {
      return ImageDescriptor.createFromImageDataProvider(zoom -> createImageData(Math.round(size * zoom / 100F)));
   }

   private static void addArrow(LineIcon icon, RGB color, boolean turned) {
      addLines(icon, SHAFT, color, turned);
      addLines(icon, HEAD, color, turned);
   }

   private static void addLines(LineIcon icon, float[] points, RGB color, boolean turned) {
      for (int i = 0; i + 3 < points.length; i += 2) {
         icon.line(
            turn(points[i], turned),
            turn(points[i + 1], turned),
            turn(points[i + 2], turned),
            turn(points[i + 3], turned),
            color,
            LINE_WIDTH
         );
      }
   }

   private static float turn(float value, boolean turned) {
      return turned ? DialogIcon.GRID - value : value;
   }
}
