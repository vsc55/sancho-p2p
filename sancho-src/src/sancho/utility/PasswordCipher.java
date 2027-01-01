package sancho.utility;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Encrypts the passwords that are saved in the settings. The core and the SSH server need the password itself, so it has to
 * be possible to read it again. In Windows only the same user of the same computer can do it (DPAPI). In the other systems
 * the key is in a file that only the user can read.
 */
public class PasswordCipher {
   private static final String WINDOWS_PREFIX = "{dpapi}";
   private static final String KEY_FILE_PREFIX = "{aes}";
   private static final String CIPHER = "AES/GCM/NoPadding";
   private static final int KEY_BYTES = 32;
   private static final int NONCE_BYTES = 12;
   private static final int TAG_BITS = 128;

   private PasswordCipher() {
   }

   public static boolean isEncrypted(String text) {
      return text.startsWith(WINDOWS_PREFIX) || text.startsWith(KEY_FILE_PREFIX);
   }

   public static String encrypt(String password) throws IOException, GeneralSecurityException {
      byte[] bytes = password.getBytes(StandardCharsets.UTF_8);

      if (WindowsDataProtection.isAvailable()) {
         return WINDOWS_PREFIX + Base64.getEncoder().encodeToString(WindowsDataProtection.protect(bytes));
      }

      byte[] nonce = new byte[NONCE_BYTES];
      new SecureRandom().nextBytes(nonce);
      byte[] encrypted = getCipher(Cipher.ENCRYPT_MODE, getKey(true), nonce).doFinal(bytes);
      byte[] result = Arrays.copyOf(nonce, NONCE_BYTES + encrypted.length);
      System.arraycopy(encrypted, 0, result, NONCE_BYTES, encrypted.length);
      return KEY_FILE_PREFIX + Base64.getEncoder().encodeToString(result);
   }

   // Fails if another user or another computer encrypted it.
   public static String decrypt(String text) throws IOException, GeneralSecurityException {
      try {
         if (text.startsWith(WINDOWS_PREFIX)) {
            if (!WindowsDataProtection.isAvailable()) {
               throw new GeneralSecurityException("Encrypted in Windows");
            }

            byte[] encrypted = Base64.getDecoder().decode(text.substring(WINDOWS_PREFIX.length()));
            return new String(WindowsDataProtection.unprotect(encrypted), StandardCharsets.UTF_8);
         }

         byte[] encrypted = Base64.getDecoder().decode(text.substring(KEY_FILE_PREFIX.length()));
         byte[] nonce = Arrays.copyOf(encrypted, NONCE_BYTES);
         Cipher cipher = getCipher(Cipher.DECRYPT_MODE, getKey(false), nonce);
         return new String(cipher.doFinal(encrypted, NONCE_BYTES, encrypted.length - NONCE_BYTES), StandardCharsets.UTF_8);
      } catch (IllegalArgumentException exception) {
         throw new GeneralSecurityException("Not a valid encrypted password", exception);
      }
   }

   private static Cipher getCipher(int mode, byte[] key, byte[] nonce) throws GeneralSecurityException {
      Cipher cipher = Cipher.getInstance(CIPHER);
      cipher.init(mode, new SecretKeySpec(key, "AES"), new GCMParameterSpec(TAG_BITS, nonce));
      return cipher;
   }

   private static synchronized byte[] getKey(boolean create) throws IOException, GeneralSecurityException {
      Path file = new File(VersionInfo.getHomeDirectory(), VersionInfo.getName() + ".key").toPath();

      if (create && !Files.exists(file)) {
         createKey(file);
      }

      byte[] key = readKey(file);
      if (key == null && create) {
         // It was left incomplete, so nothing can be read with it.
         Files.delete(file);
         createKey(file);
         key = readKey(file);
      }

      if (key == null) {
         throw new GeneralSecurityException("Not a valid key: " + file);
      }

      return key;
   }

   // Returns null if it is not a key.
   private static byte[] readKey(Path file) throws IOException {
      try {
         byte[] key = Base64.getDecoder().decode(new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1).trim());
         return key.length == KEY_BYTES ? key : null;
      } catch (IllegalArgumentException exception) {
         return null;
      }
   }

   private static void createKey(Path file) throws IOException {
      byte[] key = new byte[KEY_BYTES];
      new SecureRandom().nextBytes(key);
      Files.createDirectories(file.getParent());

      try {
         // Nobody else can read it, not even while it is being written.
         if (Files.getFileAttributeView(file.getParent(), PosixFileAttributeView.class) != null) {
            Files.createFile(file, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
         } else {
            Files.createFile(file);
         }
      } catch (FileAlreadyExistsException exception) {
         // Another window of Sancho has just created it.
         return;
      }

      Files.writeString(file, Base64.getEncoder().encodeToString(key), StandardCharsets.US_ASCII, StandardOpenOption.WRITE);
   }
}
