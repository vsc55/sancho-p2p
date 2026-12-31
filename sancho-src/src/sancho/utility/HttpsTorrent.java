package sancho.utility;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import sancho.core.ICore;
import sancho.core.Sancho;
import sancho.view.utility.dialogs.CertificateDialog;
import sancho.view.utility.dialogs.HeaderDialog;

/** The core cannot use https. Sancho brings the .torrent file, and sends it as if it were a file of this computer. */
final class HttpsTorrent {
   private static final int MAX_SIZE = 32 * 1024 * 1024;
   private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(task -> {
      Thread thread = new Thread(task, "HttpsTorrent");
      thread.setDaemon(true);
      return thread;
   });

   private static final AtomicInteger PENDING = new AtomicInteger();
   // To ask only once for the links of a site that are sent together.
   private static final Set<String> REFUSED_SITES = new HashSet<>();

   private HttpsTorrent() {
   }

   // Without the main window the program ends after the last link, so it has to wait.
   static void send(String address) {
      if (Sancho.automated) {
         transfer(address);
      } else {
         PENDING.incrementAndGet();
         EXECUTOR.execute(() -> {
            transfer(address);
            if (PENDING.decrementAndGet() == 0) {
               REFUSED_SITES.clear();
            }
         });
      }
   }

   private static void transfer(String address) {
      try {
         byte[] torrent = download(address);
         ICore core = Sancho.getCore();
         if (torrent == null) {
            Sancho.showNotice(HeaderDialog.format("sl.httpsNotTorrent", getShortAddress(address)));
         } else if (core == null || !SwissArmy.sendTorrent(torrent, core)) {
            Sancho.showNotice(HeaderDialog.format("sl.httpsNotSent", getShortAddress(address)));
         }
      } catch (UntrustedSiteException untrustedSite) {
         REFUSED_SITES.add(untrustedSite.getSite());
         Sancho.showNotice(HeaderDialog.format("sl.httpsUntrusted", untrustedSite.getExplanation()));
      } catch (IOException | RuntimeException exception) {
         Sancho.pDebug("HttpsTorrent: " + exception.getClass().getName());
         Sancho.showNotice(HeaderDialog.format("sl.httpsFailed", getShortAddress(address)));
      }
   }

   private static boolean ask(UntrustedSiteException untrustedSite) {
      return !Sancho.automated && !REFUSED_SITES.contains(untrustedSite.getSite()) && CertificateDialog.ask(untrustedSite);
   }

   // Null if it is not a torrent. It only reads the first bytes of any other file, which can be very big.
   private static byte[] download(String address) throws IOException {
      HttpURLConnection connection = TrustedSites.connect(address, HttpsTorrent::ask);

      try {
         if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
            throw new IOException("HTTP " + connection.getResponseCode());
         }

         try (InputStream input = connection.getInputStream()) {
            // A torrent is a bencoded dictionary: "d", and the length of the first key.
            byte[] start = input.readNBytes(2);
            if (start.length < 2 || start[0] != 'd' || start[1] < '0' || start[1] > '9') {
               return null;
            }

            byte[] rest = input.readNBytes(MAX_SIZE);
            if (rest.length == MAX_SIZE) {
               return null;
            }

            byte[] torrent = new byte[rest.length + 2];
            System.arraycopy(start, 0, torrent, 0, 2);
            System.arraycopy(rest, 0, torrent, 2, rest.length);
            return torrent;
         }
      } finally {
         connection.disconnect();
      }
   }

   // Without the parameters, which can have a key of the user.
   private static String getShortAddress(String address) {
      return address.replaceFirst("[?#].*", "");
   }
}
