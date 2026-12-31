package sancho.view.utility.dialogs;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import sancho.utility.VersionInfo;
import sancho.view.utility.SResources;
import sancho.view.utility.WebLauncher;

/** Shown when there is a newer release. */
public class VersionDialog extends HeaderDialog {
   private final String version;

   public VersionDialog(Shell shell, String version) {
      super(shell, SResources.getString("dlg.version.title"));
      this.version = version;
      this.setHeader(DialogIcon.STAR, SResources.getString("dlg.version.heading"), "Sancho " + version);
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      this.createVersion(composite, "dlg.version.yours", VersionInfo.getVersion());
      this.createVersion(composite, "dlg.version.latest", this.version);
      return composite;
   }

   private void createVersion(Composite composite, String labelKey, String value) {
      Label label = this.createLabel(composite, labelKey);
      label.setForeground(mix(composite.getForeground(), composite.getBackground(), 70));
      this.createWrappedLabel(composite, value, 30, 1);
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.OK_ID, SResources.getString("dlg.version.go"), true);
      this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString("b.close"), false);
   }

   protected void okPressed() {
      WebLauncher.openLink(VersionInfo.getReleasesPage());
      super.okPressed();
   }
}
