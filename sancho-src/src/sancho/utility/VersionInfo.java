package sancho.utility;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.ProgramIcon;

public class VersionInfo {
   private static String VERSION;
   private static final boolean WEB_SERVICES = true;
   private static final String BRAND = "";
   private static boolean isGNU;

   public static boolean useWebServices() {
      return true;
   }

   public static String getBugPage() {
      return "https://github.com/vsc55/sancho-p2p/issues";
   }

   public static boolean hasTray() {
      String platform = SWT.getPlatform();
      return platform.equals("win32") || platform.equals("fox") || platform.equals("gtk");
   }

   public static Image[] getProgramIcons() {
      return ProgramIcon.getWindowImages();
   }

   public static Image getTrayIcon() {
      return ProgramIcon.getTrayImage(SWT.getPlatform().equals("gtk"));
   }

   public static String getDownloadLogFile() {
      return getHomeDirectory() + getName() + ".dls";
   }

   public static String getUserHomeDirectory() {
      String homeDirectory;
      return (homeDirectory = PreferenceLoader.getHomeDirectory()) != null ? homeDirectory : System.getProperty("user.home");
   }

   // Where the ssh command keeps its keys, with the separator at the end.
   public static String getSSHDirectory() {
      return new File(getUserHomeDirectory(), ".ssh").getPath() + File.separator;
   }

   public static String getHomeDirectory() {
      String homeDirectory;
      return (homeDirectory = PreferenceLoader.getHomeDirectory()) != null
         ? homeDirectory
         : System.getProperty("user.home") + System.getProperty("file.separator") + "." + getName() + System.getProperty("file.separator");
   }

   public static String getHomePage() {
      return "https://vsc55.github.io/sancho-p2p/";
   }

   // Update check targets this fork's GitHub releases over HTTPS. The original
   // http://sancho.awardspace.com/version.php host is long dead.
   public static String getReleasesApiURL() {
      return "https://api.github.com/repos/vsc55/sancho-p2p/releases/latest";
   }

   public static String getReleasesPage() {
      return "https://github.com/vsc55/sancho-p2p/releases";
   }

   public static String getName() {
      return "sancho";
   }

   public static String getOSPlatform() {
      return System.getProperty("os.name").startsWith("Windows") ? "Windows" : System.getProperty("os.name");
   }

   public static boolean isGNU() {
      return isGNU;
   }

   public static String getSWTPlatform() {
      String platform = SWT.getPlatform();
      if (platform.equals("fox")) {
         return System.getProperty("os.name").length() > 7 && System.getProperty("os.name").startsWith("Windows") ? "win32-fox" : "fox";
      } else {
         return platform;
      }
   }

   public static String getVersion() {
      return VERSION;
   }

   // Both are numbers separated by dots, and the last one can go after a hyphen.
   public static boolean isNewer(String version, String current) {
      String[] parts = version.split("[.-]");
      String[] currentParts = current.split("[.-]");
      for (int i = 0; i < Math.max(parts.length, currentParts.length); i++) {
         int difference = getNumber(parts, i) - getNumber(currentParts, i);
         if (difference != 0) {
            return difference > 0;
         }
      }

      return false;
   }

   private static int getNumber(String[] parts, int index) {
      try {
         return index < parts.length ? Integer.parseInt(parts[index]) : 0;
      } catch (NumberFormatException notNumber) {
         return 0;
      }
   }

   public static String getBrand() {
      return "";
   }

   // Read the version filtered in from pom.xml (${project.version}) at build time,
   // instead of the number that was baked into the decompiled 0.9.4-59 source.
   private static String readBuildVersion() {
      try (InputStream in = VersionInfo.class.getResourceAsStream("/sancho/version.properties")) {
         if (in != null) {
            Properties p = new Properties();
            p.load(in);
            String v = p.getProperty("version");
            // Guard against the unfiltered placeholder (e.g. running unbuilt sources).
            if (v != null && v.length() > 0 && !v.startsWith("${")) {
               return v;
            }
         }
      } catch (IOException ioException) {
      }

      return "0.9.4-dev";
   }

   static {
      VERSION = readBuildVersion();
      isGNU = System.getProperty("java.vm.name").startsWith("GNU");
   }
}
