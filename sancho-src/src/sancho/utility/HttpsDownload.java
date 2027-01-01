package sancho.utility;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import sancho.core.ICore;
import sancho.core.Notice;
import sancho.core.NoticeType;
import sancho.core.Sancho;
import sancho.view.utility.dialogs.CertificateDialog;
import sancho.view.utility.dialogs.HeaderDialog;

/** The core cannot use https. Sancho brings the small files that it needs, and sends it what they have. */
public final class HttpsDownload {
   private static final int MAX_SIZE = 32 * 1024 * 1024;
   private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(task -> {
      Thread thread = new Thread(task, "HttpsDownload");
      thread.setDaemon(true);
      return thread;
   });

   private static final AtomicInteger PENDING = new AtomicInteger();
   // To ask only once for the links of a site that are sent together.
   private static final Set<String> REFUSED_SITES = new HashSet<>();
   private static final Set<String> SENT_ADDRESSES = Collections.synchronizedSet(new HashSet<>());

   private HttpsDownload() {
   }

   private interface Task {
      void run() throws IOException;
   }

   static void sendTorrent(String address) {
      start(address, () -> transferTorrent(address, false));
   }

   // The http addresses that Sancho gives to the core, which can lead to an https one.
   public static void remember(String address) {
      if (address.toLowerCase(Locale.ROOT).startsWith("http:")) {
         SENT_ADDRESSES.add(removeDefaultPort(address));
      }
   }

   // The core has found that. It only counts for an address of this window, not for what others or an older one sent.
   public static void onRedirected(String address) {
      if (SENT_ADDRESSES.remove(removeDefaultPort(address))) {
         start(address, () -> transferTorrent(address, true));
      }
   }

   // The core leaves it out.
   private static String removeDefaultPort(String address) {
      return address.replaceFirst("^([^/]*//[^/?#]*):80(?=[/?#]|$)", "$1");
   }

   public static void addServers(String address) {
      start(address, () -> transferServers(address));
   }

   // Without the main window the program ends after the last link, so it has to wait.
   private static void start(String address, Task task) {
      if (Sancho.automated) {
         run(address, task);
      } else {
         PENDING.incrementAndGet();
         EXECUTOR.execute(() -> {
            run(address, task);
            if (PENDING.decrementAndGet() == 0) {
               REFUSED_SITES.clear();
            }
         });
      }
   }

   private static void run(String address, Task task) {
      try {
         task.run();
      } catch (UntrustedSiteException untrustedSite) {
         REFUSED_SITES.add(untrustedSite.getSite());
         Sancho.showNotice(Notice.format(NoticeType.ERROR, "sl.httpsUntrusted", untrustedSite.getExplanation()));
      } catch (IOException | RuntimeException exception) {
         Sancho.pDebug("HttpsDownload: " + exception.getClass().getName());
         showNotice(NoticeType.ERROR, "sl.httpsFailed", address);
      }
   }

   private static void showNotice(NoticeType type, String key, String address) {
      // Without the parameters, which can have a key of the user.
      Sancho.showNotice(Notice.format(type, key, address.replaceFirst("[?#].*", "")));
   }

   private static void transferTorrent(String address, boolean redirected) throws IOException {
      // A torrent is a bencoded dictionary: "d", and the length of the first key.
      byte[] torrent = download(address, start -> start[0] == 'd' && start[1] >= '0' && start[1] <= '9');
      ICore core = Sancho.getCore();
      if (torrent == null) {
         showNotice(NoticeType.ERROR, "sl.httpsNotTorrent", address);
      } else if (core == null || !SwissArmy.sendTorrent(torrent, core)) {
         showNotice(NoticeType.ERROR, "sl.httpsNotSent", address);
      } else if (redirected) {
         showNotice(NoticeType.INFO, "sl.httpsRedirected", address);
      }
   }

   private static void transferServers(String address) throws IOException {
      byte[] file = download(address, start -> ServerMet.isServerMet(start[0]));
      List<InetSocketAddress> servers = file == null ? null : ServerMet.read(file);
      ICore core = Sancho.getCore();
      if (servers == null) {
         showNotice(NoticeType.ERROR, "sl.httpsNotServerMet", address);
      } else if (core != null) {
         for (InetSocketAddress server : servers) {
            // The message to add one server also connects to it, and here there can be hundreds.
            core.send((short)29, "n " + server.getAddress().getHostAddress() + " " + server.getPort());
         }

         Sancho.showNotice(NoticeType.INFO, HeaderDialog.format("sl.serversSent", String.valueOf(servers.size())));
      }
   }

   private static boolean ask(UntrustedSiteException untrustedSite) {
      return !Sancho.automated && !REFUSED_SITES.contains(untrustedSite.getSite()) && CertificateDialog.ask(untrustedSite);
   }

   // Null if it is not the expected kind of file. It only reads the first bytes of any other, which can be very big.
   private static byte[] download(String address, Predicate<byte[]> kind) throws IOException {
      HttpURLConnection connection = TrustedSites.connect(address, HttpsDownload::ask);

      try {
         if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
            throw new IOException("HTTP " + connection.getResponseCode());
         }

         try (InputStream input = connection.getInputStream()) {
            byte[] start = input.readNBytes(2);
            if (start.length < 2 || !kind.test(start)) {
               return null;
            }

            byte[] rest = input.readNBytes(MAX_SIZE);
            if (rest.length == MAX_SIZE) {
               return null;
            }

            byte[] file = new byte[rest.length + 2];
            System.arraycopy(start, 0, file, 0, 2);
            System.arraycopy(rest, 0, file, 2, rest.length);
            return file;
         }
      } finally {
         connection.disconnect();
      }
   }
}
