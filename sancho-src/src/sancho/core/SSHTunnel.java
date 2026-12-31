package sancho.core;

import com.jcraft.jsch.ChannelDirectTCPIP;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Proxy;
import com.jcraft.jsch.ProxyHTTP;
import com.jcraft.jsch.ProxySOCKS4;
import com.jcraft.jsch.ProxySOCKS5;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.UserInfo;
import java.io.File;
import sancho.utility.VersionInfo;
import sancho.view.utility.SResources;
import sancho.view.utility.setupWizard.HostObject;

/** The connection to the SSH server of a host, to reach its core. */
final class SSHTunnel {
   // The usual names, in the order of the ssh command.
   private static final String[] KEY_FILES = {"id_ed25519", "id_ecdsa", "id_rsa", "id_dsa"};
   private final HostObject host;
   private final UserInfo questions;
   private Session session;
   private int localPort;
   private int previewPort;

   SSHTunnel(HostObject host, UserInfo questions) {
      this.host = host;
      this.questions = questions;
   }

   // Logs in to the SSH server. Without a limit, a server that accepts the connection and says nothing would leave
   // Sancho waiting for ever.
   void open(int timeoutSeconds) throws JSchException {
      JSch jsch = new JSch();
      jsch.setKnownHosts(VersionInfo.getSSHDirectory() + "known_hosts");
      boolean hasOwnKey = !this.host.ssh_key.isEmpty();
      if (hasOwnKey) {
         this.addOwnKey(jsch);
      } else {
         this.addUsualKeys(jsch);
      }

      this.session = jsch.getSession(this.host.ssh_user, this.host.getSSHHost(), this.host.ssh_port);
      this.session.setProxy(this.createProxy());
      // The password of a chosen key is only for the key: the server must not get it.
      if (!hasOwnKey && !this.host.ssh_pass.isEmpty()) {
         this.session.setPassword(this.host.ssh_pass);
      }

      this.session.setUserInfo(this.questions);
      this.session.connect(timeoutSeconds * 1000);
   }

   private void addOwnKey(JSch jsch) throws JSchException {
      File file = new File(this.host.ssh_key);
      if (!file.isFile()) {
         throw new JSchException(SResources.getString("hm.warning.key"));
      }

      this.addKey(jsch, file);
   }

   // One that cannot be read must not stop the others, or the password.
   private void addUsualKeys(JSch jsch) {
      for (String name : KEY_FILES) {
         File file = new File(VersionInfo.getSSHDirectory() + name);
         if (file.isFile()) {
            try {
               this.addKey(jsch, file);
            } catch (JSchException exception) {
               System.err.println("addIdentity: " + exception);
            }
         }
      }
   }

   private void addKey(JSch jsch, File file) throws JSchException {
      if (this.host.ssh_pass.isEmpty()) {
         jsch.addIdentity(file.getAbsolutePath());
      } else {
         jsch.addIdentity(file.getAbsolutePath(), this.host.ssh_pass);
      }
   }

   private Proxy createProxy() {
      String user = this.host.ssh_proxy_user;
      String password = this.host.ssh_proxy_pass;
      if (hasPort(this.host.ssh_http_proxy)) {
         ProxyHTTP proxy = new ProxyHTTP(getHost(this.host.ssh_http_proxy), getPort(this.host.ssh_http_proxy));
         if (!user.isEmpty()) {
            proxy.setUserPasswd(user, password);
         }

         return proxy;
      } else if (hasPort(this.host.ssh_socks5_proxy)) {
         ProxySOCKS5 proxy = new ProxySOCKS5(getHost(this.host.ssh_socks5_proxy), getPort(this.host.ssh_socks5_proxy));
         if (!user.isEmpty()) {
            proxy.setUserPasswd(user, password);
         }

         return proxy;
      } else if (hasPort(this.host.ssh_socks4_proxy)) {
         ProxySOCKS4 proxy = new ProxySOCKS4(getHost(this.host.ssh_socks4_proxy), getPort(this.host.ssh_socks4_proxy));
         if (!user.isEmpty()) {
            proxy.setUserPasswd(user, password);
         }

         return proxy;
      } else {
         return null;
      }
   }

   private static boolean hasPort(String address) {
      return address.indexOf(':') > 0;
   }

   private static String getHost(String address) {
      return address.substring(0, address.indexOf(':'));
   }

   private static int getPort(String address) {
      return Integer.parseInt(address.substring(address.indexOf(':') + 1));
   }

   // Opens the entrances of the tunnel in free ports of this computer.
   void forwardPorts() throws JSchException {
      this.localPort = this.session.setPortForwardingL(0, this.host.getForwardHost(), this.host.port);
      if (this.host.ssh_fwd_p) {
         this.previewPort = this.session.setPortForwardingL(0, this.host.getForwardHost(), this.host.ssh_prport);
      }
   }

   int getLocalPort() {
      return this.localPort;
   }

   int getPreviewPort() {
      return this.previewPort;
   }

   // Whether it can still be used for this host.
   boolean isOpenFor(HostObject otherHost) {
      return this.host == otherHost && this.session != null && this.session.isConnected();
   }

   boolean reachesCore(int timeoutSeconds) {
      try {
         ChannelDirectTCPIP channel = this.createCoreChannel();
         channel.connect(timeoutSeconds * 1000);
         channel.disconnect();
         return true;
      } catch (JSchException exception) {
         return false;
      }
   }

   // A connection to the core without a local port, not opened yet.
   ChannelDirectTCPIP createCoreChannel() throws JSchException {
      ChannelDirectTCPIP channel = (ChannelDirectTCPIP)this.session.openChannel("direct-tcpip");
      channel.setHost(this.host.getForwardHost());
      channel.setPort(this.host.port);
      return channel;
   }

   String getServerVersion() {
      return this.session.getServerVersion();
   }

   // It also frees the local ports.
   void close() {
      if (this.session != null) {
         this.session.disconnect();
      }
   }
}
