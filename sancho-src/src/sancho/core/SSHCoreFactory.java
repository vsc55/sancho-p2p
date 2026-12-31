package sancho.core;

import com.jcraft.jsch.JSchException;
import java.io.IOException;
import java.net.Socket;
import org.eclipse.swt.widgets.Display;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.setupWizard.HostObject;

public class SSHCoreFactory extends CoreFactory {
   private HostObject host;
   private volatile SSHTunnel tunnel;
   private volatile boolean starting;

   public SSHCoreFactory(Display display) {
      super(display);
   }

   public String getConnectedString() {
      return super.getConnectedString() + " " + (this.tunnel == null ? "" : "| " + this.tunnel.getServerVersion());
   }

   public void disconnectSSH() {
      if (this.tunnel != null) {
         this.tunnel.close();
         this.tunnel = null;
      }
   }

   // An address of the command line that is not the one of the saved connection does not use its tunnel.
   private boolean needsTunnel() {
      return this.host.use_ssh && this.host.hostname.equals(this.getHostname()) && this.host.port == this.port;
   }

   // After a problem with the core, the tunnel is still open for the next attempt.
   public int initializeSSH() {
      if (this.tunnel != null && this.needsTunnel() && this.tunnel.isOpenFor(this.host)) {
         return 0;
      }

      this.disconnectSSH();
      if (!this.needsTunnel()) {
         return 0;
      }

      SSHTunnel newTunnel = new SSHTunnel(this.host, new SSHQuestions(this.display, null, () -> true, this.host));

      try {
         newTunnel.open(PreferenceLoader.loadInt("connectionTimeout"));
         newTunnel.forwardPorts();
         this.tunnel = newTunnel;
         return 0;
      } catch (JSchException | RuntimeException exception) {
         exception.printStackTrace();
         newTunnel.close();
         String address = this.host.getSSHAddress();
         return this.autoReconnecting ? 2 : this.onUnreachable("dlg.noTunnel.heading", address, SSHMessage.getReason(exception, address));
      }
   }

   protected Socket openSocket() throws IOException {
      return this.tunnel == null ? super.openSocket() : new Socket(HostObject.LOCAL_HOST, this.tunnel.getLocalPort());
   }

   // The tunnel accepts any connection in this computer, and closes it if there is nothing at the other end.
   protected int onConnectionDenied() {
      if (this.tunnel != null && !this.tunnel.reachesCore(PreferenceLoader.loadInt("connectionTimeout"))) {
         String text = HeaderDialog.format("hm.test.notForwarded", this.host.getForwardHost() + ":" + this.host.port);
         return this.onUnreachable("dlg.noCore.heading", this.host.getAddress(), text);
      }

      return super.onConnectionDenied();
   }

   // The address has the password, so without the tunnel it does not go to the network.
   public String getHTTPAddress() {
      if (this.tunnel == null) {
         return super.getHTTPAddress();
      }

      return HostObject.LOCAL_HOST + ":" + (this.host.ssh_fwd_p ? String.valueOf(this.tunnel.getPreviewPort()) : this.getHTTPPort());
   }

   public void readPreferences(int hostIndex, boolean reload) {
      super.readPreferences(hostIndex, reload);
      if (this.host == null || reload) {
         this.host = HostObject.load(this.getHostIndex());
      }
   }

   public void setDisconnected() {
      // While it connects, the tunnel is needed to know why the core does not answer, and for the next attempt.
      if (!this.starting) {
         this.disconnectSSH();
      }

      super.setDisconnected();
   }

   public int startCore() {
      this.starting = true;

      try {
         int result = this.initializeSSH();
         if (result == OK) {
            result = super.startCore();
         }

         if (result == CLOSE) {
            this.disconnectSSH();
         }

         return result;
      } finally {
         this.starting = false;
      }
   }
}
