package sancho.view.utility.setupWizard;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.jface.preference.PreferenceStore;
import sancho.view.preferences.PreferenceLoader;

/**
 * A core that Sancho can connect to, as it is saved in the preferences. The first one is the default. The host and the
 * port are always the ones of the core, with a tunnel or without it.
 */
public class HostObject implements Cloneable {
   public static final String LOCAL_HOST = "127.0.0.1";
   private static final int TUNNEL_FORMAT = 2;
   private static final String[] OLD_NAMES = {"ssh_rhost", "ssh_rport", "ssh_lport", "ssh_plport"};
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
   public boolean ssh_fwd_p = false;
   public int ssh_prport = 4080;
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

   // Without an SSH server, it is the computer of the core.
   public String getSSHHost() {
      return this.ssh_host.isEmpty() ? this.hostname : this.ssh_host;
   }

   public String getSSHAddress() {
      return this.getSSHHost() + ":" + this.ssh_port;
   }

   // The core as the SSH server sees it. A core only accepts its own computer until allowed_ips changes.
   public String getForwardHost() {
      return this.getSSHHost().equalsIgnoreCase(this.hostname) ? LOCAL_HOST : this.hostname;
   }

   private static boolean isLocalHost(String name) {
      return name.equals(LOCAL_HOST) || name.equalsIgnoreCase("localhost");
   }

   // Until 0.9.19, the host and the port of a connection with a tunnel were the entrance of the tunnel in this computer,
   // and the ones of the core were apart. The values that were not changed are not in the file.
   public static void convertOldTunnels() {
      PreferenceStore store = PreferenceLoader.getPreferenceStore();

      for (int index = 0; index == 0 || PreferenceLoader.contains(getPrefix(index) + "hostname"); index++) {
         String prefix = getPrefix(index);
         if (PreferenceLoader.loadBoolean(prefix + "use_ssh") && !PreferenceLoader.contains(prefix + "ssh_format")) {
            HostObject host = load(index);
            host.ssh_host = loadString(prefix + "ssh_host", index == 0 ? "192.168.0.1" : "");
            if (isLocalHost(host.hostname) && host.port == loadPort(prefix + "ssh_lport", 4001)) {
               host.hostname = loadString(prefix + "ssh_rhost", LOCAL_HOST);
               host.port = loadPort(prefix + "ssh_rport", 4001);
               if (isLocalHost(host.hostname) && !host.ssh_host.isEmpty()) {
                  host.hostname = host.ssh_host;
                  host.ssh_host = "";
               }
            }

            host.save(store, index);
         }
      }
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
      this.use_ssh = PreferenceLoader.loadBoolean(prefix + "use_ssh");
      this.ssh_fwd_p = PreferenceLoader.loadBoolean(prefix + "ssh_fwd_p");
      this.ssh_prport = loadPort(prefix + "ssh_prport", this.ssh_prport);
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
      store.setValue(prefix + "use_ssh", this.use_ssh);
      store.setValue(prefix + "ssh_fwd_p", this.ssh_fwd_p);
      store.setValue(prefix + "ssh_prport", this.ssh_prport);
      store.setValue(prefix + "ssh_http_proxy", this.ssh_http_proxy);
      store.setValue(prefix + "ssh_socks5_proxy", this.ssh_socks5_proxy);
      store.setValue(prefix + "ssh_socks4_proxy", this.ssh_socks4_proxy);
      store.setValue(prefix + "ssh_proxy_user", this.ssh_proxy_user);
      store.setValue(prefix + "ssh_proxy_pass", this.ssh_proxy_pass);
      store.setValue(prefix + "ssh_format", TUNNEL_FORMAT);

      for (String name : OLD_NAMES) {
         store.setToDefault(prefix + name);
      }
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
