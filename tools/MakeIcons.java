import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.ImageLoader;
import org.eclipse.swt.graphics.RGB;
import sancho.view.utility.ProgramIcon;

/**
 * Writes the files with the icon of Sancho for the installers and the documentation, from the drawing that the program
 * uses (ProgramIcon). Run it from the root of the repository after changing that class:
 *
 *   mvn -B -ntp package
 *   java -cp target/sancho-VERSION-all.jar tools/MakeIcons.java
 */
public class MakeIcons {
   private static final int[] WINDOWS_SIZES = {16, 20, 24, 32, 40, 48, 64, 128, 256};
   private static final int PNG_IN_ICO_SIZE = 256;
   private static final int ICO_HEADER_SIZE = 6;
   private static final int ICO_ENTRY_SIZE = 16;
   private static final int BITMAP_HEADER_SIZE = 40;
   private static final Map<String, Integer> PICTURES = new LinkedHashMap<>();

   static {
      PICTURES.put("packaging/linux/sancho.png", 256);
      PICTURES.put("docs/img/logo.png", 256);
      PICTURES.put("appimage/sancho.png", 256);
      PICTURES.put("appimage/usr/share/icons/hicolor/256x256/apps/sancho.png", 256);
      PICTURES.put("appimage/usr/bin/distrib/sancho-64.png", 64);
      PICTURES.put("appimage/usr/bin/distrib/sancho-128.png", 128);
      PICTURES.put("appimage/usr/bin/distrib/sancho-256.png", 256);
   }

   // The type of each picture in the macOS file and its size in pixels.
   private record MacPicture(String type, int size) {
   }

   private static final List<MacPicture> MAC_PICTURES = List.of(
      new MacPicture("icp4", 16),
      new MacPicture("icp5", 32),
      new MacPicture("ic11", 32),
      new MacPicture("ic12", 64),
      new MacPicture("ic07", 128),
      new MacPicture("ic13", 256),
      new MacPicture("ic08", 256),
      new MacPicture("ic14", 512),
      new MacPicture("ic09", 512),
      new MacPicture("ic10", 1024)
   );

   public static void main(String[] args) throws IOException {
      for (Map.Entry<String, Integer> picture : PICTURES.entrySet()) {
         write(picture.getKey(), createPng(picture.getValue()));
      }

      write("packaging/windows/sancho.ico", createIco());
      write("packaging/macos/sancho.icns", createIcns());
   }

   private static void write(String file, byte[] content) throws IOException {
      Files.write(Path.of(file), content);
      System.out.println(file + ": " + content.length + " bytes");
   }

   private static byte[] createPng(int size) {
      ByteArrayOutputStream output = new ByteArrayOutputStream();
      ImageLoader loader = new ImageLoader();
      loader.data = new ImageData[]{ProgramIcon.createImageData(size)};
      loader.save(output, SWT.IMAGE_PNG);
      return output.toByteArray();
   }

   private static byte[] createIco() throws IOException {
      ByteArrayOutputStream pictures = new ByteArrayOutputStream();
      int start = ICO_HEADER_SIZE + ICO_ENTRY_SIZE * WINDOWS_SIZES.length;
      ByteBuffer header = allocate(start);
      header.putShort((short)0).putShort((short)1).putShort((short)WINDOWS_SIZES.length);

      for (int size : WINDOWS_SIZES) {
         byte[] picture = size == PNG_IN_ICO_SIZE ? createPng(size) : createBitmap(size);
         // 256 is written as 0.
         header.put((byte)size).put((byte)size).put((byte)0).put((byte)0).putShort((short)1).putShort((short)32);
         header.putInt(picture.length).putInt(start + pictures.size());
         pictures.write(picture);
      }

      ByteArrayOutputStream output = new ByteArrayOutputStream();
      output.write(header.array());
      pictures.writeTo(output);
      return output.toByteArray();
   }

   // A bitmap of 32 bits from the last row to the first one, with an empty mask after it.
   private static byte[] createBitmap(int size) {
      ImageData data = ProgramIcon.createImageData(size);
      int maskRowSize = (size + 31) / 32 * 4;
      ByteBuffer bitmap = allocate(BITMAP_HEADER_SIZE + size * size * 4 + maskRowSize * size);
      bitmap.putInt(BITMAP_HEADER_SIZE).putInt(size).putInt(size * 2).putShort((short)1).putShort((short)32);
      bitmap.position(BITMAP_HEADER_SIZE);

      for (int y = size - 1; y >= 0; y--) {
         for (int x = 0; x < size; x++) {
            RGB color = data.palette.getRGB(data.getPixel(x, y));
            bitmap.put((byte)color.blue).put((byte)color.green).put((byte)color.red).put((byte)data.getAlpha(x, y));
         }
      }

      return bitmap.array();
   }

   private static byte[] createIcns() throws IOException {
      ByteArrayOutputStream pictures = new ByteArrayOutputStream();

      for (MacPicture picture : MAC_PICTURES) {
         byte[] png = createPng(picture.size());
         pictures.write(createMacHeader(picture.type(), png.length));
         pictures.write(png);
      }

      ByteArrayOutputStream output = new ByteArrayOutputStream();
      output.write(createMacHeader("icns", pictures.size()));
      pictures.writeTo(output);
      return output.toByteArray();
   }

   private static byte[] createMacHeader(String type, int contentSize) {
      ByteBuffer header = ByteBuffer.allocate(8);
      header.put(type.getBytes(StandardCharsets.US_ASCII)).putInt(contentSize + 8);
      return header.array();
   }

   private static ByteBuffer allocate(int size) {
      return ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
   }
}
