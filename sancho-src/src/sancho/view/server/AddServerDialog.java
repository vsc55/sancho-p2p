package sancho.view.server;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import sancho.model.mldonkey.Network;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HostDialog;

/** Adds a server by its address, in one of the networks that have servers. */
class AddServerDialog extends HostDialog {
   private static final int DEFAULT_PORT = 4661;
   private final List<Network> networks = new ArrayList<>();
   private Combo networkCombo;
   private Network network;
   private InetAddress address;

   AddServerDialog(Shell shell, Network[] networks) {
      super(shell, DialogIcon.SERVER, SResources.getString("dlg.server.heading"), DEFAULT_PORT);

      for (Network candidate : networks) {
         if (candidate.isEnabled() && candidate.hasServers()) {
            this.networks.add(candidate);
         }
      }
   }

   Network getNetwork() {
      return this.network;
   }

   InetAddress getAddress() {
      return this.address;
   }

   protected void createFields(Composite composite) {
      super.createFields(composite);
      this.createLabel(composite, "s.network");
      this.networkCombo = new Combo(composite, SWT.READ_ONLY);
      this.networkCombo.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      this.networks.forEach(candidate -> this.networkCombo.add(candidate.getName()));
      this.networkCombo.select(0);
   }

   protected String validate() {
      return this.networks.isEmpty() ? SResources.getString("dlg.server.noNetwork") : super.validate();
   }

   // The core takes a number and not a name. If it is not found, the window stays open.
   protected void okPressed() {
      String name = this.getHostText();

      try {
         this.address = InetAddress.getByName(name);
         this.network = this.networks.get(this.networkCombo.getSelectionIndex());
         super.okPressed();
      } catch (UnknownHostException exception) {
         this.showProblem(format("dlg.host.notFound", name));
      }
   }
}
