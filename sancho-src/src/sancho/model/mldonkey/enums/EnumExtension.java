package sancho.model.mldonkey.enums;

import java.util.TreeMap;

public class EnumExtension extends AbstractEnum {
   public static final EnumExtension UNKNOWN = new EnumExtension(0, "", "ft_unknown");
   public static final EnumExtension AUDIO = new EnumExtension(1, "audio", "ft_sound");
   public static final EnumExtension VIDEO = new EnumExtension(2, "video", "ft_video");
   public static final EnumExtension ARCHIVE = new EnumExtension(4, "archive", "ft_archive");
   public static final EnumExtension CDIMAGE = new EnumExtension(8, "cdimage", "ft_disc");
   public static final EnumExtension IMAGE = new EnumExtension(16, "image", "ft_image");
   public static final EnumExtension DOCUMENT = new EnumExtension(32, "document", "ft_document");
   public static final EnumExtension PROGRAM = new EnumExtension(64, "program", "ft_application");
   public static final EnumExtension EMULECOLLECTION = new EnumExtension(128, "emulecollection", "ft_list");
   protected static final TreeMap EXT_MAP = new TreeMap();

   private final String iconKey;

   private EnumExtension(int value, String name, String iconKey) {
      super(value, "e.extension." + name);
      this.iconKey = iconKey;
   }

   // The key of its icon in SResources.
   public String getIconKey() {
      return this.iconKey;
   }

   private static synchronized void ADD_TO_MAP(EnumExtension extension, String[] extensions) {
      for (int i = 0; i < extensions.length; i++) {
         EXT_MAP.put(extensions[i], extension);
      }
   }

   public static synchronized EnumExtension GET_EXT(String extension) {
      EnumExtension result = (EnumExtension)EXT_MAP.get(extension);
      if (result == null) {
         int length = extension.length();
         if (length == 3) {
            String lowerCase = extension.toLowerCase();
            if (lowerCase.startsWith("r")) {
               String numberPart = lowerCase.substring(1);

               try {
                  Integer.parseInt(numberPart);
                  result = ARCHIVE;
               } catch (Exception exception) {
               }
            }
         }
      }

      return result;
   }

   static {
      ADD_TO_MAP(
         AUDIO,
         new String[]{
            "669", "aac", "ac3", "aif", "aiff", "alac", "amf", "ams", "ape", "au", "dbm", "dmf", "dsf", "dsm", "dts",
            "far", "flac", "it", "m4a", "m4b", "mdl", "med", "mid", "midi", "mka", "mod", "mol", "mp1", "mp2", "mp3",
            "mpa", "mpc", "mpp", "mtm", "nst", "oga", "ogg", "okt", "opus", "psm", "ptm", "ra", "rmi", "s3m", "stm",
            "tta", "ult", "umx", "wav", "wma", "wow", "wv", "xm"
         }
      );
      ADD_TO_MAP(
         VIDEO,
         new String[]{
            "3g2", "3gp", "3gp2", "3gpp", "asf", "avi", "divx", "f4v", "flv", "m1v", "m2ts", "m2v", "m4v", "mkv", "mov",
            "mp1v", "mp2v", "mp4", "mpe", "mpeg", "mpg", "mps", "mpv", "mpv1", "mpv2", "mts", "ogm", "ogv", "qt", "ram",
            "rm", "rmvb", "rv", "rv9", "swf", "ts", "vivo", "vob", "webm", "wmv", "xvid"
         }
      );
      ADD_TO_MAP(
         DOCUMENT,
         new String[]{
            "azw3", "chm", "css", "csv", "diz", "djvu", "doc", "docx", "dot", "epub", "hlp", "htm", "html", "json",
            "log", "md", "mobi", "nfo", "odp", "ods", "odt", "pdf", "pps", "ppt", "pptx", "ps", "rtf", "srt", "txt",
            "wri", "xls", "xlsx", "xml"
         }
      );
      ADD_TO_MAP(
         ARCHIVE,
         new String[]{
            "7z", "ace", "alz", "arj", "bz", "bz2", "cab", "cb7", "cbr", "cbz", "gz", "hqx", "lha", "lz", "lz4", "lzh",
            "lzma", "msi", "rar", "sea", "sit", "tar", "tbz2", "tgz", "txz", "uc2", "xz", "z", "zip", "zipx", "zst"
         }
      );
      ADD_TO_MAP(
         CDIMAGE,
         new String[]{
            "bin", "bwa", "bwi", "bws", "bwt", "ccd", "cue", "dmg", "dmz", "img", "iso", "mdf", "mds", "nrg", "qcow2",
            "sub", "toast", "vdi", "vhd", "vhdx", "vmdk"
         }
      );
      ADD_TO_MAP(
         IMAGE,
         new String[]{
            "avif", "bmp", "dcx", "emf", "gif", "heic", "heif", "ico", "jfif", "jpeg", "jpg", "pct", "pcx", "pic",
            "pict", "png", "psd", "psp", "raw", "svg", "tga", "tif", "tiff", "webp", "wmf", "xif"
         }
      );
      ADD_TO_MAP(
         PROGRAM,
         new String[]{
            "apk", "appimage", "bat", "cmd", "com", "deb", "exe", "flatpak", "jar", "pkg", "rpm", "sh", "snap"
         }
      );
      ADD_TO_MAP(EMULECOLLECTION, new String[]{"emulecollection"});
   }
}
