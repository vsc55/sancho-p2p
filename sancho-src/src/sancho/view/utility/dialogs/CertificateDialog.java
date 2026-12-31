package sancho.view.utility.dialogs;

import java.text.DateFormat;
import java.util.Date;
import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;
import javax.security.auth.x500.X500Principal;
import java.security.cert.X509Certificate;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import sancho.core.Sancho;
import sancho.utility.TrustedSites;
import sancho.utility.UntrustedSiteException;
import sancho.view.utility.SResources;

/** Shows a certificate that is not valid, and asks if the site can be allowed, as a web browser does. */
public class CertificateDialog extends DetailDialog {
   private final UntrustedSiteException exception;

   private CertificateDialog(Shell shell, UntrustedSiteException exception) {
      super(shell, SResources.getString("dlg.certificate"), 660, false);
      this.exception = exception;
      boolean changed = exception.getProblem() == UntrustedSiteException.Problem.CHANGED;
      this.setTone(changed ? Tone.DANGER : Tone.WARNING);
      this.setHeader(DialogIcon.LOCK, exception.getExplanation(), SResources.getString("dlg.certificate.header"));
   }

   // From another thread, which waits for the answer. The settings already have the site when it returns true.
   public static boolean ask(UntrustedSiteException exception) {
      Display display = Sancho.getDisplay();
      boolean[] allowed = new boolean[1];
      if (display != null && !display.isDisposed()) {
         display.syncExec(() -> allowed[0] = new CertificateDialog(display.getActiveShell(), exception).open() == OK);
      }

      return allowed[0];
   }

   protected void okPressed() {
      TrustedSites.allow(this.exception);
      super.okPressed();
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      X509Certificate certificate = this.exception.getCertificate();
      Composite panel = this.createPanel(composite, DialogIcon.FILE, SResources.getString("dlg.certificate"));
      this.addFact(panel, "dlg.certificate.subject", getName(certificate.getSubjectX500Principal()), 1);
      this.addFact(panel, "dlg.certificate.issuer", getName(certificate.getIssuerX500Principal()), 1);
      this.addFact(panel, "dlg.certificate.from", getDate(certificate.getNotBefore()), 1);
      this.addFact(panel, "dlg.certificate.until", getDate(certificate.getNotAfter()), 1);
      this.addFact(panel, "dlg.certificate.fingerprint", TrustedSites.getFingerprint(certificate), 2);
      this.createWrappedLabel(composite, SResources.getString("dlg.certificate.risk"), 80, 1);
      this.createWrappedLabel(composite, SResources.getString("dlg.certificate.remember"), 80, 1);
      return composite;
   }

   private void addFact(Composite panel, String nameKey, String value, int columns) {
      setFact(this.createFact(panel, SResources.getString(nameKey), columns), value);
   }

   // Enter cancels.
   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.OK_ID, SResources.getString("b.allowSite"), false);
      this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString("b.cancel"), true).setFocus();
   }

   private static String getDate(Date date) {
      return DateFormat.getDateInstance(DateFormat.LONG, SResources.getLocale()).format(date);
   }

   private static String getName(X500Principal principal) {
      try {
         for (Rdn part : new LdapName(principal.getName()).getRdns()) {
            if (part.getType().equalsIgnoreCase("CN")) {
               return String.valueOf(part.getValue());
            }
         }
      } catch (InvalidNameException invalidName) {
         // The whole text.
      }

      return principal.getName();
   }
}
