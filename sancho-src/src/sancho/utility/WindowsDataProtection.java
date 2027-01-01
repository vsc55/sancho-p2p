package sancho.utility;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;
import java.security.GeneralSecurityException;

/** The encryption of Windows for the data of a user (DPAPI). Only the same user can read it, in the same computer. */
class WindowsDataProtection {
   private static final int NO_WINDOWS = 1;
   private static final boolean AVAILABLE = System.getProperty("os.name").startsWith("Windows") && load();

   public interface Crypt32 extends StdCallLibrary {
      boolean CryptProtectData(Blob input, String description, Blob entropy, Pointer reserved, Pointer prompt, int flags, Blob output);

      boolean CryptUnprotectData(Blob input, Pointer description, Blob entropy, Pointer reserved, Pointer prompt, int flags, Blob output);
   }

   public interface Kernel32 extends StdCallLibrary {
      Pointer LocalFree(Pointer memory);
   }

   @Structure.FieldOrder({"size", "data"})
   public static class Blob extends Structure {
      public int size;
      public Pointer data;
   }

   // Apart, so that they are only loaded in Windows.
   private static class Libraries {
      private static final Crypt32 CRYPT = Native.load("crypt32", Crypt32.class, W32APIOptions.UNICODE_OPTIONS);
      private static final Kernel32 KERNEL = Native.load("kernel32", Kernel32.class, W32APIOptions.UNICODE_OPTIONS);
   }

   private WindowsDataProtection() {
   }

   private static boolean load() {
      try {
         return Libraries.CRYPT != null && Libraries.KERNEL != null;
      } catch (LinkageError error) {
         error.printStackTrace();
         return false;
      }
   }

   static boolean isAvailable() {
      return AVAILABLE;
   }

   static byte[] protect(byte[] bytes) throws GeneralSecurityException {
      Blob output = new Blob();
      boolean done = Libraries.CRYPT.CryptProtectData(createBlob(bytes), null, null, null, null, NO_WINDOWS, output);
      return takeBytes(done, output);
   }

   static byte[] unprotect(byte[] bytes) throws GeneralSecurityException {
      Blob output = new Blob();
      boolean done = Libraries.CRYPT.CryptUnprotectData(createBlob(bytes), null, null, null, null, NO_WINDOWS, output);
      return takeBytes(done, output);
   }

   private static Blob createBlob(byte[] bytes) {
      Blob blob = new Blob();
      blob.size = bytes.length;
      blob.data = new Memory(Math.max(1, bytes.length));
      blob.data.write(0L, bytes, 0, bytes.length);
      return blob;
   }

   private static byte[] takeBytes(boolean done, Blob output) throws GeneralSecurityException {
      if (!done) {
         throw new GeneralSecurityException("Windows error " + Native.getLastError());
      }

      try {
         return output.data.getByteArray(0L, output.size);
      } finally {
         output.data.clear(output.size);
         Libraries.KERNEL.LocalFree(output.data);
      }
   }
}
