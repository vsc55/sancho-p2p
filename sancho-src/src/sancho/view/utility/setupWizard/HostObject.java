package sancho.view.utility.setupWizard;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.jface.preference.PreferenceStore;
import sancho.view.preferences.PreferenceLoader;

/** A core that Sancho can connect to, as it is saved in the preferences. The first one is the default. */
public class HostObject implements Cloneable {
   public static final String LOCAL_HOST = "127.0.0.1";
   public String hostname = LOCAL_HOST;
   public String username = "admin";
   public String password = "";
   public String description = "";
   public int coreProtocol = 0;
   public int port = 4001;
   public String ssh_host = "";
   public String ssh_user = "";
   public String ssh_pass = "";
   public String ssh_key = "";
   public String ssh_http_proxy = "";
   public String ssh_socks5_proxy = "";
   public String ssh_socks4_proxy = "";
   public String ssh_proxy_user = "";
   public String ssh_proxy_pass = "";
   public int ssh_port = 22;
   public String ssh_rhost = LOCAL_HOST;
   public int ssh_rport = 4001;
   public int ssh_lport = 4001;
   public boolean ssh_fwd_p = false;
   public int ssh_prport = 4080;
   public int ssh_plport = 4080;
   public boolean ask_pass = false;
   public boolean use_ssh = false;

   public static HostObject load(int index) {
      HostObject host = new HostObject();
      host.read(index);
      return host;
   }

   public static List<HostObject> loadAll() {
      List<HostObject> hosts = new ArrayList<>();

      do {
         hosts.add(load(hosts.size()));
      } while (PreferenceLoader.contains(getPrefix(hosts.size()) + "hostname"));

      return hosts;
   }

   // The number of saved hosts can be larger than the number of hosts, and then the others are removed.
   public static void saveAll(List<HostObject> hosts, int savedCount) {
      PreferenceStore store = PreferenceLoader.getPreferenceStore();

      for (int index = 0; index < hosts.size(); index++) {
         hosts.get(index).save(store, index);
      }

      for (int index = hosts.size(); index < savedCount; index++) {
         remove(store, index);
      }

      PreferenceLoader.saveStore();
   }

   public String getAddress() {
      return this.hostname + ":" + this.port;
   }

   // The core as the SSH server sees it.
   public String getRemoteAddress() {
      return this.ssh_rhost + ":" + this.ssh_rport;
   }

   // The connection to the core goes into the tunnel by this computer.
   public boolean entersTunnel() {
      return this.use_ssh && this.port == this.ssh_lport && (this.hostname.equals(LOCAL_HOST) || this.hostname.equalsIgnoreCase("localhost"));
   }

   public HostObject copy() {
      try {
         return (HostObject)this.clone();
      } catch (CloneNotSupportedException exception) {
         throw new IllegalStateException(exception);
      }
   }

   private static String getPrefix(int index) {
      return "hm_" + index + "_";
   }

   private static String loadString(String name, String missing) {
      return PreferenceLoader.contains(name) ? PreferenceLoader.loadString(name) : missing;
   }

   private static int loadPort(String name, int missing) {
      return PreferenceLoader.contains(name) ? PreferenceLoader.loadInt(name) : missing;
   }

   private void read(int index) {
      String prefix = getPrefix(index);
      this.hostname = loadString(prefix + "hostname", this.hostname);
      this.username = loadString(prefix + "username", "");
      this.password = loadString(prefix + "password", this.password);
      this.port = loadPort(prefix + "port", this.port);
      this.description = loadString(prefix + "description", this.description);
      this.coreProtocol = PreferenceLoader.loadInt(prefix + "coreProtocol");
      this.ask_pass = PreferenceLoader.loadBoolean(prefix + "ask_pass");
      this.ssh_host = loadString(prefix + "ssh_host", this.ssh_host);
      this.ssh_user = loadString(prefix + "ssh_user", this.ssh_user);
      this.ssh_pass = loadString(prefix + "ssh_pass", this.ssh_pass);
      this.ssh_key = loadString(prefix + "ssh_key", this.ssh_key);
      this.ssh_port = loadPort(prefix + "ssh_port", this.ssh_port);
      this.ssh_rhost = loadString(prefix + "ssh_rhost", this.ssh_rhost);
      this.ssh_rport = loadPort(prefix + "ssh_rport", this.ssh_rport);
      this.ssh_lport = loadPort(prefix + "ssh_lport", this.ssh_lport);
      this.use_ssh = PreferenceLoader.loadBoolean(prefix + "use_ssh");
      this.ssh_fwd_p = PreferenceLoader.loadBoolean(prefix + "ssh_fwd_p");
      this.ssh_prport = loadPort(prefix + "ssh_prport", this.ssh_prport);
      this.ssh_plport = loadPort(prefix + "ssh_plport", this.ssh_plport);
      this.ssh_http_proxy = loadString(prefix + "ssh_http_proxy", this.ssh_http_proxy);
      this.ssh_socks5_proxy = loadString(prefix + "ssh_socks5_proxy", this.ssh_socks5_proxy);
      this.ssh_socks4_proxy = loadString(prefix + "ssh_socks4_proxy", this.ssh_socks4_proxy);
      this.ssh_proxy_user = loadString(prefix + "ssh_proxy_user", this.ssh_proxy_user);
      this.ssh_proxy_pass = loadString(prefix + "ssh_proxy_pass", this.ssh_proxy_pass);
   }

   private void save(PreferenceStore store, int index) {
      String prefix = getPrefix(index);
      store.setValue(prefix + "hostname", this.hostname);
      store.setValue(prefix + "port", this.port);
      store.setValue(prefix + "username", this.username);
      store.setValue(prefix + "password", this.password);
      store.setValue(prefix + "description", this.description);
      store.setValue(prefix + "coreProtocol", this.coreProtocol);
      store.setValue(prefix + "ask_pass", this.ask_pass);
      store.setValue(prefix + "ssh_host", this.ssh_host);
      store.setValue(prefix + "ssh_user", this.ssh_user);
      store.setValue(prefix + "ssh_pass", this.ssh_pass);
      store.setValue(prefix + "ssh_key", this.ssh_key);
      store.setValue(prefix + "ssh_port", this.ssh_port);
      store.setValue(prefix + "ssh_rhost", this.ssh_rhost);
      store.setValue(prefix + "ssh_rport", this.ssh_rport);
      store.setValue(prefix + "ssh_lport", this.ssh_lport);
      store.setValue(prefix + "use_ssh", this.use_ssh);
      store.setValue(prefix + "ssh_fwd_p", this.ssh_fwd_p);
      store.setValue(prefix + "ssh_prport", this.ssh_prport);
      store.setValue(prefix + "ssh_plport", this.ssh_plport);
      store.setValue(prefix + "ssh_http_proxy", this.ssh_http_proxy);
      store.setValue(prefix + "ssh_socks5_proxy", this.ssh_socks5_proxy);
      store.setValue(prefix + "ssh_socks4_proxy", this.ssh_socks4_proxy);
      store.setValue(prefix + "ssh_proxy_user", this.ssh_proxy_user);
      store.setValue(prefix + "ssh_proxy_pass", this.ssh_proxy_pass);
   }

   private static void remove(PreferenceStore store, int index) {
      String prefix = getPrefix(index);

      for (String name : store.preferenceNames()) {
         if (name.startsWith(prefix)) {
            store.setToDefault(name);
         }
      }
   }
}
