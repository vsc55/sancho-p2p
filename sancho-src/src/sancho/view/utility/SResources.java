package sancho.view.utility;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.StringTokenizer;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.jface.resource.ImageRegistry;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.PaletteData;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.program.Program;
import sancho.model.mldonkey.enums.EnumExtension;
import sancho.model.mldonkey.enums.EnumNetwork;
import sancho.utility.VersionInfo;
import sancho.view.preferences.PreferenceLoader;

public class SResources {
   private static ImageRegistry imageRegistry;
   private static boolean hasImages;
   private static Locale locale;
   private static Hashtable stringRegistry;
   private static final String miscDirectory = "m/";
   private static final String flagDirectory = "f/";
   public static final Class imagesClass = SResources.class$sancho$view$MainWindow == null
      ? (SResources.class$sancho$view$MainWindow = class$("sancho.view.MainWindow"))
      : SResources.class$sancho$view$MainWindow;
   public static final String imagesDirectory = "img/";
   public static final String S_ES = "";
   public static final String S_PERCENT = "%";
   public static final String S_SPACE = " ";
   public static final String S_SLASH2 = " / ";
   public static final String S_SLASH = "/";
   public static final String S_COLON = ": ";
   public static final String S_COMMA = ", ";
   public static final String S_OBS = " (";
   public static final String S_OB = "(";
   public static final String S_CB = ")";
   public static final String S_DASH = "-";
   public static final String S_NL = "\n";
   public static final String S_DOT = ".";
   public static final String[] SA_Z = new String[]{"z"};
   public static final String S_0 = "0";
   public static final String S_00 = "00";
   public static final String S_PNG = ".png";
   private static final HashMap ppHashMap = new HashMap();
   // $VF: synthetic field
   static Class class$sancho$view$MainWindow;

   private SResources() {
   }

   public static synchronized Program getOSPreviewApp(String extension) {
      if (!ppHashMap.containsKey(extension)) {
         ppHashMap.put(extension, Program.findProgram(extension));
      }

      return (Program)ppHashMap.get(extension);
   }

   public static void initialize() {
      if (!hasImages) {
         createImageRegistry();
         hasImages = true;
      }
   }

   public static String[] getPreviewApps(String fileName) {
      ArrayList apps = new ArrayList();
      String previewExtensions = PreferenceLoader.loadString("previewExtensions");
      if (previewExtensions.equals("")) {
         return null;
      } else {
         StringTokenizer tokenizer = new StringTokenizer(previewExtensions, ";");
         String extension = "";
         String app = "";

         while (tokenizer.hasMoreTokens()) {
            extension = tokenizer.nextToken();
            if (tokenizer.hasMoreTokens()) {
               app = tokenizer.nextToken();
               if (fileName.toLowerCase().endsWith(extension.toLowerCase())) {
                  apps.add(app);
               }
            }
         }

         if (!PreferenceLoader.loadString("previewExecutable").equals("")) {
            apps.add(PreferenceLoader.loadString("previewExecutable"));
         }

         if (apps.size() == 0) {
            return null;
         } else {
            String[] result = new String[apps.size()];
            apps.toArray(result);
            return result;
         }
      }
   }

   // The icon is the one of the type of file, never the one of the program of Windows, which only comes in one size.
   private static String getFileTypeKey(String extension) {
      extension = extension.toLowerCase(Locale.ROOT);

      switch (extension) {
         case "pdf":
            return "ft_pdf";
         case "nfo":
            return "ft_info";
         case "torrent":
            return "ft_torrent";
         default:
            EnumExtension type = EnumExtension.GET_EXT(extension);
            return (type == null ? EnumExtension.UNKNOWN : type).getIconKey();
      }
   }

   public static Image getFileTypeImage(String extension) {
      return getImage(getFileTypeKey(extension));
   }

   public static ImageDescriptor getFileTypeImageDescriptor(String extension) {
      return getImageDescriptor(getFileTypeKey(extension));
   }

   public static synchronized Image getImage(String name) {
      return getImageRegistry().get(name);
   }

   public static synchronized ImageDescriptor getImageDescriptor(String name) {
      return getImageRegistry().getDescriptor(name);
   }

   private static ImageRegistry getImageRegistry() {
      if (imageRegistry == null) {
         imageRegistry = new ImageRegistry();
      }

      return imageRegistry;
   }

   public static synchronized void putImage(String name, Image image) {
      try {
         getImageRegistry().put(name, image);
      } catch (IllegalArgumentException illegalArgument) {
         illegalArgument.printStackTrace();
      }
   }

   public static synchronized void putImage(String name, ImageDescriptor descriptor) {
      try {
         getImageRegistry().put(name, descriptor);
      } catch (IllegalArgumentException illegalArgument) {
         illegalArgument.printStackTrace();
      }
   }

   public static String getString(String key) {
      String value = (String)stringRegistry.get(key);
      return value == null ? key : value.intern();
   }

   private static void createImageRegistry() {
      ImageRegistry registry = getImageRegistry();
      ProgramIcon.register(registry);
      InterfaceIcons.register(registry);
      createNetworksIcons(registry);
      createLogoIcons(registry);
      createFlagIcons(registry);
   }

   public static void createLogoIcons(ImageRegistry registry) {
      String[] names = new String[]{
         "360share",
         "abc",
         "amule",
         "apache",
         "arctic",
         "ares",
         "artemis",
         "avicora",
         "azureus",
         "bearshare",
         "bitcomet",
         "bitlord",
         "bitpump",
         "bitrocket",
         "bitsonwheels",
         "bitspirit",
         "bittornado",
         "bittyrant",
         "blizzard",
         "btuga",
         "cdonkey",
         "deluge",
         "edonkey",
         "emule",
         "etomi",
         "exeem",
         "flashget",
         "foxtorrent",
         "g3",
         "halite",
         "hurricane",
         "hybrid",
         "hydranode",
         "imesh",
         "kazaa",
         "ktorrent",
         "libtorrent",
         "limewire",
         "lmule",
         "lphant",
         "mainline",
         "microsoft",
         "mldonkey",
         "morph",
         "opera",
         "osprey",
         "pando",
         "qbittorrent",
         "retriever",
         "rufus",
         "shareaza",
         "symtorrent",
         "torrentstorm",
         "transmission",
         "tribler",
         "tuotu",
         "unix",
         "utorrent",
         "vagaa",
         "wyzo",
         "xantorrent",
         "xolox",
         "xtorrent",
         "ziptorrent"
      };

      for (int i = 0; i < names.length; i++) {
         registry.put(names[i], createID_M(names[i]));
      }
   }

   public static void createFlagIcons(ImageRegistry registry) {
      String[] names = new String[]{
         "a1",
         "a2",
         "ad",
         "ae",
         "af",
         "ag",
         "ai",
         "al",
         "am",
         "an",
         "ao",
         "ap",
         "aq",
         "ar",
         "as",
         "at",
         "au",
         "aw",
         "az",
         "ba",
         "bb",
         "bd",
         "be",
         "bf",
         "bg",
         "bh",
         "bi",
         "bj",
         "bm",
         "bn",
         "bo",
         "br",
         "bs",
         "bt",
         "bv",
         "bw",
         "by",
         "bz",
         "ca",
         "cc",
         "cd",
         "cf",
         "cg",
         "ch",
         "ci",
         "ck",
         "cl",
         "cm",
         "cn",
         "co",
         "cr",
         "cu",
         "cv",
         "cx",
         "cy",
         "cz",
         "de",
         "dj",
         "dk",
         "dm",
         "do",
         "dz",
         "ec",
         "ee",
         "eg",
         "eh",
         "er",
         "es",
         "et",
         "eu",
         "fi",
         "fj",
         "fk",
         "fm",
         "fo",
         "fr",
         "fx",
         "ga",
         "gb",
         "gd",
         "ge",
         "gf",
         "gh",
         "gi",
         "gl",
         "gm",
         "gn",
         "gp",
         "gq",
         "gr",
         "gs",
         "gt",
         "gu",
         "gw",
         "gy",
         "hk",
         "hm",
         "hn",
         "hr",
         "ht",
         "hu",
         "id",
         "ie",
         "il",
         "in",
         "io",
         "iq",
         "ir",
         "is",
         "it",
         "jm",
         "jo",
         "jp",
         "ke",
         "kg",
         "kh",
         "ki",
         "km",
         "kn",
         "kp",
         "kr",
         "kw",
         "ky",
         "kz",
         "la",
         "lb",
         "lc",
         "li",
         "lk",
         "lr",
         "ls",
         "lt",
         "lu",
         "lv",
         "ly",
         "ma",
         "mc",
         "md",
         "mg",
         "mh",
         "mk",
         "ml",
         "mm",
         "mn",
         "mo",
         "mp",
         "mq",
         "mr",
         "ms",
         "mt",
         "mu",
         "mv",
         "mw",
         "mx",
         "my",
         "mz",
         "na",
         "nc",
         "ne",
         "nf",
         "ng",
         "ni",
         "nl",
         "no",
         "np",
         "nr",
         "nu",
         "nz",
         "o1",
         "om",
         "pa",
         "pe",
         "pf",
         "pg",
         "ph",
         "pk",
         "pl",
         "pm",
         "pn",
         "pr",
         "ps",
         "pt",
         "pw",
         "py",
         "qa",
         "re",
         "ro",
         "ru",
         "rw",
         "sa",
         "sb",
         "sc",
         "sd",
         "se",
         "sg",
         "sh",
         "si",
         "sj",
         "sk",
         "sl",
         "sm",
         "sn",
         "so",
         "sr",
         "st",
         "sv",
         "sy",
         "sz",
         "tc",
         "td",
         "tf",
         "tg",
         "th",
         "tj",
         "tk",
         "tm",
         "tn",
         "to",
         "tp",
         "tr",
         "tt",
         "tv",
         "tw",
         "tz",
         "ua",
         "ug",
         "um",
         "us",
         "uy",
         "uz",
         "va",
         "vc",
         "ve",
         "vg",
         "vi",
         "vn",
         "vu",
         "wf",
         "ws",
         "ye",
         "yt",
         "yu",
         "za",
         "zm",
         "zr",
         "zw",
         "tl",
         "ax",
         "gg",
         "im",
         "je",
         "rs",
         "me"
      };

      for (int i = 0; i < names.length; i++) {
         registry.put("f_" + names[i], createID_F(names[i]));
      }
   }

   public static void createNetworksIcons(ImageRegistry registry) {
      for (EnumNetwork network : EnumNetwork.ALL) {
         for (NetworkIcon.State state : NetworkIcon.State.values()) {
            registry.put(network.getImageString(state), NetworkIcon.createDescriptor(network.getIcon(), network.getColor(), state));
         }
      }
   }

   // A lighter copy of a picture, also sharp with any display scaling. The one who asks for it has to dispose it.
   public static Image createActiveImage(ImageDescriptor descriptor) {
      return new Image(null, (int zoom) -> createActiveImageData(descriptor.getImageData(zoom)));
   }

   // A pixel is transparent either by the transparent pixel of the palette or by the alpha channel.
   private static ImageData createActiveImageData(ImageData imageData) {
      if (imageData == null) {
         return null;
      }

      PaletteData sourcePalette = imageData.palette;
      PaletteData rgbaPalette = new PaletteData(0xFF0000, 0xFF00, 0xFF);
      ImageData active = new ImageData(imageData.width, imageData.height, 24, rgbaPalette);
      active.alphaData = new byte[imageData.width * imageData.height];

      for (int x = 0; x < imageData.width; x++) {
         for (int y = 0; y < imageData.height; y++) {
            int pixel = imageData.getPixel(x, y);
            int alpha = pixel == imageData.transparentPixel ? 0 : imageData.getAlpha(x, y);
            if (alpha == 0) {
               active.setAlpha(x, y, 0);
               continue;
            }

            Color color = WidgetFactory.changeColor(sourcePalette.getRGB(pixel), 20, 255);
            active.setPixel(x, y, rgbaPalette.getPixel(color.getRGB()));
            active.setAlpha(x, y, alpha);
            color.dispose();
         }
      }

      return active;
   }

   private static ImageDescriptor createRawImage(String path) {
      return new MyImageDescriptor(path);
   }

   private static ImageDescriptor createID_M(String name) {
      return createRawImage("m/" + name + ".png");
   }

   private static ImageDescriptor createID_F(String name) {
      return createRawImage("f/" + name + ".png");
   }

   // The language of the texts.
   public static Locale getLocale() {
      return locale;
   }

   // $VF: synthetic method
   static Class class$(String className) {
      try {
         return Class.forName(className);
      } catch (ClassNotFoundException notFound) {
         throw new NoClassDefFoundError(notFound.getMessage());
      }
   }

   static {
      String localeCode = PreferenceLoader.loadString("locale");
      if (PreferenceLoader.getLocaleString() != null) {
         localeCode = PreferenceLoader.getLocaleString();
      }

      // Language is driven by the "locale" preference (or the -locale option), never by
      // the OS locale: this Control disables ResourceBundle's default-locale fallback, so
      // an unset or unknown locale resolves to the bundled English base, not the system
      // one. Translations (sancho_<locale>.properties) ship on the classpath in the jar;
      // a matching file dropped in the home dir still overrides them.
      ResourceBundle.Control noOsFallback = new ResourceBundle.Control() {
         public Locale getFallbackLocale(String baseName, Locale locale) {
            return null;
         }
      };
      String homeDir = VersionInfo.getHomeDirectory();
      String bundleName = VersionInfo.getName();
      ClassLoader classpathLoader = SResources.class.getClassLoader();
      ResourceBundle bundle;
      try {
         if (localeCode == null || localeCode.equals("")) {
            bundle = ResourceBundle.getBundle(bundleName, Locale.ROOT, classpathLoader, noOsFallback);
         } else {
            String language = "";
            String country = "";
            String variant = "";
            StringTokenizer localeParts = new StringTokenizer(localeCode, "_");
            if (localeParts.countTokens() > 0) {
               language = localeParts.nextToken();
            }

            if (localeParts.countTokens() > 0) {
               country = localeParts.nextToken();
            }

            if (localeParts.countTokens() > 0) {
               variant = localeParts.nextToken();
            }

            Locale preferredLocale = new Locale(language, country, variant);
            File homeOverride = new File(homeDir + bundleName + "_" + localeCode + ".properties");
            if (homeOverride.exists()) {
               URLClassLoader homeLoader = new URLClassLoader(new URL[]{new URL("file:///" + homeDir)}, classpathLoader);
               bundle = ResourceBundle.getBundle(bundleName, preferredLocale, homeLoader, noOsFallback);
            } else {
               bundle = ResourceBundle.getBundle(bundleName, preferredLocale, classpathLoader, noOsFallback);
            }
         }
      } catch (Exception exception) {
         bundle = ResourceBundle.getBundle(bundleName, Locale.ROOT, classpathLoader, noOsFallback);
      }

      locale = bundle.getLocale().equals(Locale.ROOT) ? Locale.ENGLISH : bundle.getLocale();
      stringRegistry = new Hashtable();
      Enumeration keys = bundle.getKeys();

      while (keys.hasMoreElements()) {
         String key = (String)keys.nextElement();
         String value = bundle.getString(key);
         stringRegistry.put(key.intern(), value.intern());
      }
   }
}
