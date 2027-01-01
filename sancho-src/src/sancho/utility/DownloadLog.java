package sancho.utility;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/** The file with the history of the finished downloads, with one line for each one. */
public final class DownloadLog {
   // Old versions wrote in the encoding of the system, which was nearly always this one or one that it contains.
   private static final Charset OLD_CHARSET = Charset.forName("windows-1252");

   private DownloadLog() {
   }

   private static Path getPath() {
      return Path.of(VersionInfo.getDownloadLogFile());
   }

   public static void append(String line) throws IOException {
      Files.writeString(getPath(), line + "\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
   }

   // The same file can have lines of old and new versions. Empty if there is no file.
   public static List<String> readLines() throws IOException {
      List<String> lines = new ArrayList<>();
      if (Files.exists(getPath())) {
         ByteArrayOutputStream line = new ByteArrayOutputStream();
         for (byte value : Files.readAllBytes(getPath())) {
            if (value == '\n' || value == '\r') {
               addLine(lines, line);
            } else {
               line.write(value);
            }
         }

         addLine(lines, line);
      }

      return lines;
   }

   private static void addLine(List<String> lines, ByteArrayOutputStream line) {
      if (line.size() > 0) {
         lines.add(decode(line.toByteArray()));
         line.reset();
      }
   }

   private static String decode(byte[] bytes) {
      try {
         return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
      } catch (CharacterCodingException notUtf8) {
         return new String(bytes, OLD_CHARSET);
      }
   }
}
