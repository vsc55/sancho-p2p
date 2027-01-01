package sancho.view.viewer.actions;

import org.eclipse.jface.action.Action;
import sancho.utility.SwissArmy;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.SResources;
import sancho.view.utility.WebLauncher;

/** Opens the page of a file in a web site: the one that comes with Sancho, or one of the preferences. */
public class WebServicesAction extends Action {
   /** The site that comes with Sancho. The ones of the preferences are numbered from 1, as their rows. */
   public static final int ED2K_STATS = 0;
   private static final String ED2K_STATS_URL = "https://ed2k.shortypower.org/?hash=";
   private final int service;
   private final String md4;
   private final String ed2k;
   private final long size;

   public WebServicesAction(int service, String md4, String ed2k, long size) {
      this.service = service;
      this.md4 = md4;
      this.ed2k = ed2k;
      this.size = size;
      this.setImageDescriptor(SResources.getImageDescriptor("web-link"));
      this.setText(service == ED2K_STATS ? SResources.getString("mi.web.ed2kStats") : PreferenceLoader.loadString("webServiceName" + service));
   }

   public void run() {
      launch(this.service, this.md4, this.ed2k, this.size);
   }

   public static void launch(int service, String md4, String ed2k, long size) {
      if (service == ED2K_STATS) {
         WebLauncher.openLink(ED2K_STATS_URL + md4);
         return;
      }

      String url = PreferenceLoader.loadString("webServiceURL" + service);
      url = SwissArmy.replaceAll(url, "%FILEMD4%", md4);
      url = SwissArmy.replaceAll(url, "%FILEHASH%", md4);
      url = SwissArmy.replaceAll(url, "%FILEED2K%", ed2k);
      url = SwissArmy.replaceAll(url, "%FILESIZE%", String.valueOf(size));
      WebLauncher.openLink(url);
   }
}
