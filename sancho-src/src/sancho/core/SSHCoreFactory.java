package sancho.core;

import com.jcraft.jsch.JSchException;
import org.eclipse.swt.widgets.Display;
import sancho.utility.SwissArmy;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.setupWizard.HostObject;

public class SSHCoreFactory extends CoreFactory {
   private HostObject host;
   private SSHTunnel tunnel;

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

   // Whether the tunnel of this connection is the one that has this port of this computer.
   boolean isLocalPort(int port) {
      return this.tunnel != null && this.host.ssh_lport == port;
   }

   public int initializeSSH() {
      if (!this.host.use_ssh || SwissArmy.portInUse(this.host.ssh_lport)) {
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
         String address = this.host.ssh_host + ":" + this.host.ssh_port;
         return this.autoReconnecting ? 2 : this.onUnreachable("dlg.noTunnel.heading", address, SSHMessage.getReason(exception, address));
      }
   }

   public String getHTTPPort() {
      return this.host.ssh_fwd_p ? String.valueOf(this.host.ssh_plport) : super.getHTTPPort();
   }

   public void readPreferences(int hostIndex, boolean reload) {
      super.readPreferences(hostIndex, reload);
      if (this.host == null || reload) {
         this.host = HostObject.load(this.getHostIndex());
      }
   }

   public void setDisconnected() {
      this.disconnectSSH();
      super.setDisconnected();
   }

   public int startCore() {
      int sshResult = this.initializeSSH();
      return sshResult != 2 && sshResult != 1 ? super.startCore() : sshResult;
   }
}
