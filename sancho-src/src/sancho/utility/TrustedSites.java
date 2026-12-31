package sancho.utility;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.Socket;
import java.net.URL;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509ExtendedTrustManager;
import sancho.view.preferences.PreferenceLoader;

/**
 * Connections to addresses that the user gives, which can be of an internal service with its own certificate. As in a web
 * browser, a certificate that is not valid is refused unless the user allows the site, which is a host and a port. The
 * check of new versions does not use this: it always needs a valid certificate.
 */
public final class TrustedSites {
   // For a site that the user wrote, whose certificate is not known.
   public static final String ANY_CERTIFICATE = "*";
   private static final String SITES = "httpsTrustedSites";
   private static final String TRUST_ALL = "httpsTrustAll";
   private static final int CONNECT_TIMEOUT = 15000;
   private static final int READ_TIMEOUT = 30000;
   private static final int HTTPS_PORT = 443;

   private TrustedSites() {
   }

   // Each site with the fingerprint of the certificate that it can use.
   public static Map<String, String> load() {
      Map<String, String> sites = new TreeMap<>();

      for (String entry : PreferenceLoader.loadString(SITES).split(";")) {
         int separator = entry.indexOf('|');
         if (separator > 0) {
            sites.put(entry.substring(0, separator), entry.substring(separator + 1));
         }
      }

      return sites;
   }

   // From the user interface, because the settings tell their changes to the windows.
   public static void save(Map<String, String> sites) {
      StringBuilder text = new StringBuilder();
      sites.forEach((site, fingerprint) -> text.append(site).append('|').append(fingerprint).append(';'));
      PreferenceLoader.getPreferenceStore().setValue(SITES, text.toString());
      PreferenceLoader.saveStore();
   }

   public static void allow(UntrustedSiteException exception) {
      Map<String, String> sites = load();
      sites.put(exception.getSite(), getFingerprint(exception.getCertificate()));
      save(sites);
   }

   // The host and the port of an address, which can have no protocol. Null if it is not right.
   public static String getSite(String address) {
      String text = address.trim();

      try {
         URL url = new URL(text.contains("://") ? text : "https://" + text);
         boolean valid = url.getProtocol().equals("https") && url.getHost().matches("[^\\s|;]+") && url.getPort() <= 65535;
         return valid ? getSite(url.getHost(), url.getPort()) : null;
      } catch (MalformedURLException malformedUrl) {
         return null;
      }
   }

   private static String getSite(String host, int port) {
      boolean ipv6 = host.indexOf(':') != -1 && !host.startsWith("[");
      return (ipv6 ? "[" + host + "]" : host.toLowerCase(Locale.ROOT)) + ":" + (port == -1 ? HTTPS_PORT : port);
   }

   public static String getFingerprint(X509Certificate certificate) {
      try {
         byte[] digest = MessageDigest.getInstance("SHA-256").digest(certificate.getEncoded());
         return HexFormat.ofDelimiter(":").withUpperCase().formatHex(digest);
      } catch (GeneralSecurityException securityException) {
         throw new IllegalStateException(securityException);
      }
   }

   // Connects, and waits for the answer. For a certificate that is not valid it asks if the site can be allowed, in this
   // same thread, and then tries again. A redirection can lead to a second site. Java does not follow by itself the ones
   // from http to https.
   public static HttpURLConnection connect(String address, Predicate<UntrustedSiteException> question) throws IOException {
      URL url = new URL(address);

      while (true) {
         HttpURLConnection connection = (HttpURLConnection)url.openConnection();
         connection.setConnectTimeout(CONNECT_TIMEOUT);
         connection.setReadTimeout(READ_TIMEOUT);
         Checker checker = null;

         try {
            if (connection instanceof HttpsURLConnection) {
               checker = new Checker();
               // Not shared, so that a site that is no longer allowed can't go on with an earlier session.
               SSLContext context = SSLContext.getInstance("TLS");
               context.init(null, new TrustManager[]{checker}, null);
               ((HttpsURLConnection)connection).setSSLSocketFactory(context.getSocketFactory());
            }

            URL redirection = getSecureRedirection(connection);
            if (redirection == null) {
               return connection;
            }

            connection.disconnect();
            url = redirection;
         } catch (GeneralSecurityException securityException) {
            throw new IOException(securityException);
         } catch (IOException ioException) {
            connection.disconnect();
            if (checker == null || checker.refusal == null) {
               throw ioException;
            } else if (!question.test(checker.refusal)) {
               throw checker.refusal;
            }
         }
      }
   }

   // Null if there is none. It can't go on forever: from https it never comes back to http.
   private static URL getSecureRedirection(HttpURLConnection connection) throws IOException {
      String location = connection.getResponseCode() / 100 == 3 ? connection.getHeaderField("Location") : null;
      if (location == null || connection instanceof HttpsURLConnection) {
         return null;
      }

      URL url = new URL(connection.getURL(), location);
      return url.getProtocol().equals("https") ? url : null;
   }

   /** The usual checks of Java, with the exceptions of the user. */
   private static class Checker extends X509ExtendedTrustManager {
      private final X509ExtendedTrustManager system;
      private volatile UntrustedSiteException refusal;

      Checker() throws GeneralSecurityException {
         TrustManagerFactory factory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
         factory.init((KeyStore)null);
         this.system = (X509ExtendedTrustManager)factory.getTrustManagers()[0];
      }

      public void checkServerTrusted(X509Certificate[] chain, String authType, Socket socket) throws CertificateException {
         if (PreferenceLoader.loadBoolean(TRUST_ALL)) {
            return;
         }

         try {
            this.system.checkServerTrusted(chain, authType, socket);
         } catch (CertificateException certificateException) {
            SSLSession session = ((SSLSocket)socket).getHandshakeSession();
            String site = getSite(session.getPeerHost(), session.getPeerPort());
            String allowed = load().get(site);
            if (!ANY_CERTIFICATE.equals(allowed) && !getFingerprint(chain[0]).equals(allowed)) {
               UntrustedSiteException.Problem problem = allowed != null
                  ? UntrustedSiteException.Problem.CHANGED
                  : this.getProblem(chain, authType);
               this.refusal = new UntrustedSiteException(site, chain[0], problem, certificateException);
               throw certificateException;
            }
         }
      }

      private UntrustedSiteException.Problem getProblem(X509Certificate[] chain, String authType) {
         try {
            chain[0].checkValidity();
         } catch (CertificateException notValidNow) {
            return UntrustedSiteException.Problem.EXPIRED;
         }

         try {
            // Without the connection it does not check the name.
            this.system.checkServerTrusted(chain, authType);
            return UntrustedSiteException.Problem.OTHER_NAME;
         } catch (CertificateException unknown) {
            return UntrustedSiteException.Problem.UNKNOWN;
         }
      }

      public void checkServerTrusted(X509Certificate[] chain, String authType, SSLEngine engine) throws CertificateException {
         this.system.checkServerTrusted(chain, authType, engine);
      }

      public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
         this.system.checkServerTrusted(chain, authType);
      }

      public void checkClientTrusted(X509Certificate[] chain, String authType, Socket socket) throws CertificateException {
         this.system.checkClientTrusted(chain, authType, socket);
      }

      public void checkClientTrusted(X509Certificate[] chain, String authType, SSLEngine engine) throws CertificateException {
         this.system.checkClientTrusted(chain, authType, engine);
      }

      public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
         this.system.checkClientTrusted(chain, authType);
      }

      public X509Certificate[] getAcceptedIssuers() {
         return this.system.getAcceptedIssuers();
      }
   }
}
