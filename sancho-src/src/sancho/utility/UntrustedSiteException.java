package sancho.utility;

import java.io.IOException;
import java.security.cert.X509Certificate;
import sancho.view.utility.dialogs.HeaderDialog;

/** The certificate of an https site is not valid, and the user has not allowed it. */
public class UntrustedSiteException extends IOException {
   public enum Problem {
      UNKNOWN("https.unknown"),
      EXPIRED("https.expired"),
      OTHER_NAME("https.otherName"),
      // Not the one that the user allowed.
      CHANGED("https.changed");

      private final String key;

      Problem(String key) {
         this.key = key;
      }
   }

   private final String site;
   private final transient X509Certificate certificate;
   private final Problem problem;

   UntrustedSiteException(String site, X509Certificate certificate, Problem problem, Throwable cause) {
      super(site + ": " + problem, cause);
      this.site = site;
      this.certificate = certificate;
      this.problem = problem;
   }

   public String getSite() {
      return this.site;
   }

   public X509Certificate getCertificate() {
      return this.certificate;
   }

   public Problem getProblem() {
      return this.problem;
   }

   // A sentence for the user.
   public String getExplanation() {
      return HeaderDialog.format(this.problem.key, this.site);
   }
}
