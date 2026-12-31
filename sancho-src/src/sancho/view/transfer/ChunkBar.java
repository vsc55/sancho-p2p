package sancho.view.transfer;

import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.PaletteData;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.graphics.Rectangle;
import sancho.model.mldonkey.Client;
import sancho.model.mldonkey.File;
import sancho.model.mldonkey.Network;
import sancho.utility.SwissArmy;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.WidgetFactory;

/**
 * Paints the bar with the chunks of a download, or with the ones that a client has of it. The picture is calculated
 * with the real pixels of the screen, so that it is sharp with any display scaling.
 */
public final class ChunkBar {
   private static final RGB BLACK = new RGB(0, 0, 0);
   private static final RGB UNKNOWN = new RGB(62, 62, 62);
   private static final int PARTIAL_HEIGHT = 2;
   private static final int PROGRESS_HEIGHT = 4;
   private static final int MIN_TEXT_WIDTH = 30;

   private static RGB clientAColor0;
   private static RGB clientAColor1;
   private static RGB clientAColor2;
   private static RGB clientCColor2;
   private static RGB fileAColor0;
   private static RGB fileCColor1;
   private static RGB fileCColor2;
   private static RGB fileCColor3;
   private static RGB fileIRGB;
   private static RGB progressColor1;
   private static RGB progressColor2;
   private static Color textColor;
   private static Font textFont;
   private static boolean showPercent;
   private static int maxLength;

   private ChunkBar() {
   }

   public static void loadPreferences() {
      clientAColor0 = PreferenceLoader.loadRGB("chunkClientAColor0");
      clientAColor1 = PreferenceLoader.loadRGB("chunkClientAColor1");
      clientAColor2 = PreferenceLoader.loadRGB("chunkClientAColor2");
      clientCColor2 = PreferenceLoader.loadRGB("chunkClientCColor2");
      fileAColor0 = PreferenceLoader.loadRGB("chunkFileAColor0");
      fileCColor1 = PreferenceLoader.loadRGB("chunkFileCColor1");
      fileCColor2 = PreferenceLoader.loadRGB("chunkFileCColor2");
      fileCColor3 = PreferenceLoader.loadRGB("chunkFileCColor3");
      fileIRGB = PreferenceLoader.loadRGB("chunkFileIRGB");
      progressColor1 = PreferenceLoader.loadRGB("chunkProgress1");
      progressColor2 = PreferenceLoader.loadRGB("chunkProgress2");
      textColor = PreferenceLoader.loadColor("chunkText");
      textFont = PreferenceLoader.loadFont("tableFontData");
      showPercent = PreferenceLoader.loadBoolean("displayChunkGraphPercent");
      maxLength = PreferenceLoader.loadInt("maxChunkGraphLength");
   }

   /** The bar of a row of the downloads: with the limit of length and the percentage of the preferences. */
   public static void paintRow(GC gc, Rectangle area, Client client, File file) {
      paint(gc, area, client, file, null, maxLength);
      if (showPercent && client == null && area.width > MIN_TEXT_WIDTH) {
         paintPercent(gc, area, file);
      }
   }

   /** The bar of a client, or the one of the file if it is null. The network is only for the availability in it. */
   public static void paint(GC gc, Rectangle area, Client client, File file, Network network) {
      paint(gc, area, client, file, network, 0);
   }

   private static void paint(GC gc, Rectangle area, Client client, File file, Network network, int limit) {
      if (area.width > 0 && area.height > 0) {
         String chunks = file.getChunks();
         String avail = getAvail(client, file, network);
         boolean known = avail != null && !avail.isEmpty() && avail.length() == chunks.length();
         int length = !known ? 1 : limit > 0 ? Math.min(limit, chunks.length()) : chunks.length();
         RGB[] colors = new RGB[length];
         boolean[] partial = new boolean[length];
         if (known) {
            int maxAvail = avail.chars().max().getAsInt();

            for (int i = 0; i < length; i++) {
               int chunk = (int)((long)i * chunks.length() / length);
               char state = chunks.charAt(chunk);
               char chunkAvail = avail.charAt(chunk);
               colors[i] = client != null ? getClientColor(state, chunkAvail) : getFileColor(state, chunkAvail, maxAvail);
               partial[i] = client == null && state == '1';
            }
         } else {
            colors[0] = UNKNOWN;
         }

         float progress = known && client == null ? file.getPercent() / 100 : 0;
         RGB corner = gc.getBackground().getRGB();
         Image image = new Image(gc.getDevice(), (int zoom) -> createImageData(area.width, area.height, zoom / 100F, colors, partial, progress, corner));
         gc.drawImage(image, area.x, area.y);
         image.dispose();
      }
   }

   private static String getAvail(Client client, File file, Network network) {
      if (client != null) {
         return client.getFileAvailability(file.getId());
      } else {
         return network != null && file.hasAvails() ? file.getAvails(network) : file.getAvail();
      }
   }

   private static RGB getClientColor(char state, char avail) {
      if (state == '2') {
         return clientCColor2;
      } else {
         return avail == '0' ? clientAColor0 : avail == '2' ? clientAColor2 : clientAColor1;
      }
   }

   private static RGB getFileColor(char state, char avail, int maxAvail) {
      if (state == '2') {
         return fileCColor2;
      } else if (state == '3') {
         return fileCColor3;
      } else if (avail == 0) {
         return fileAColor0;
      } else {
         int amount = (avail * 10 / maxAvail - 10) * 10;
         return new RGB(
            WidgetFactory.modifyIntColor(fileIRGB.red, amount),
            WidgetFactory.modifyIntColor(fileIRGB.green, amount),
            WidgetFactory.modifyIntColor(fileIRGB.blue, amount)
         );
      }
   }

   // The colors go from black at the top to the whole color in the middle, and back to black at the bottom.
   private static ImageData createImageData(
      int areaWidth, int areaHeight, float scale, RGB[] colors, boolean[] partial, float progress, RGB corner
   ) {
      int width = Math.max(1, Math.round(areaWidth * scale));
      int height = Math.max(1, Math.round(areaHeight * scale));
      int partialTop = height - Math.round(PARTIAL_HEIGHT * scale);
      int progressHeight = Math.round(PROGRESS_HEIGHT * scale);
      int progressWidth = (int)(progress * (width - 1));
      int cornerSize = Math.round(scale);
      PaletteData palette = new PaletteData(0xFF0000, 0xFF00, 0xFF);
      ImageData imageData = new ImageData(width, height, 24, palette);

      for (int x = 0; x < width; x++) {
         int column = (int)((long)x * colors.length / width);
         boolean sideColumn = x < cornerSize || x >= width - cornerSize;

         for (int y = 0; y < height; y++) {
            RGB color;
            if (sideColumn && (y < cornerSize || y >= height - cornerSize)) {
               color = corner;
            } else if (y < progressHeight && x < progressWidth) {
               color = mix(progressColor1, progressColor2, (float)x / progressWidth);
            } else if (partial[column] && y >= partialTop) {
               color = fileCColor1;
            } else {
               color = mix(BLACK, colors[column], Math.min(1, 2F * Math.min(y, height - 1 - y) / height));
            }

            imageData.setPixel(x, y, palette.getPixel(color));
         }
      }

      return imageData;
   }

   private static RGB mix(RGB from, RGB to, float amount) {
      return new RGB(
         Math.round(from.red + (to.red - from.red) * amount),
         Math.round(from.green + (to.green - from.green) * amount),
         Math.round(from.blue + (to.blue - from.blue) * amount)
      );
   }

   // Aligned to the right of the space of "100%", so that the texts of all the rows are in line.
   private static void paintPercent(GC gc, Rectangle area, File file) {
      Font font = gc.getFont();
      Color foreground = gc.getForeground();
      gc.setFont(textFont);
      gc.setForeground(textColor);
      Point longest = gc.textExtent(SwissArmy.percentToString(100));
      String text = file.getPercentString();
      int x = area.x + (area.width + longest.x) / 2 - gc.textExtent(text).x;
      int y = area.y + Math.max(0, (area.height - longest.y) / 2);
      gc.drawString(text, x, y, true);
      gc.setFont(font);
      gc.setForeground(foreground);
   }
}
