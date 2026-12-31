package sancho.model.mldonkey;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The options that the core only applies when it starts. The core does not say which ones they are, so they are the ones
 * marked with "restart" in its source. A changed one is pending until the core restarts.
 */
class RestartOptions {
   private static final Set<String> NAMES = Set.of(
      "buffer_writes_delay",
      "client_bind_addr",
      "config_files_security_space",
      "download_sample_rate",
      "gift_port",
      "gui_bind_addr",
      "gui_port",
      "html_mods_vd_gfx_h_intervall",
      "http_bind_addr",
      "http_port",
      "run_as_group",
      "run_as_groupgid",
      "run_as_user",
      "run_as_useruid",
      "save_options_delay",
      "save_progress_delay",
      "share_scan_interval",
      "telnet_bind_addr",
      "telnet_port",
      "upnp_port_forwarding",
      "BT-client_port",
      "BT-import_new_torrents_interval",
      "BT-tracker_port",
      "ED2K-Kademlia-port",
      "ED2K-Overnet-port",
      "ED2K-Overnet-protocol_connect_version",
      "ED2K-Overnet-protocol_connectreply_version",
      "ED2K-port",
      "ED2K-remove_old_servers_delay",
      "FT-client_port",
      "G2-client_port",
      "GNUT-client_port",
      "SLSK-client_port"
   );
   // Two connections to a core that did not restart give almost the same time.
   private static final long START_TOLERANCE = 10000L;
   // Of the last core that said when it started. A new connection to it can find options already changed.
   private static String lastHost;
   private static long lastStart;
   private static Map<String, String> lastValues;
   // The values that the core uses: the first ones that it said.
   private final Map<String, String> usedValues = new ConcurrentHashMap<>();
   private boolean startKnown;

   static boolean contains(String name) {
      return NAMES.contains(name);
   }

   void addValue(String name, String value) {
      if (contains(name) && value != null) {
         this.usedValues.putIfAbsent(name, value);
      }
   }

   void setUptime(String host, int seconds) {
      synchronized (RestartOptions.class) {
         if (this.startKnown || seconds <= 0) {
            return;
         }

         this.startKnown = true;
         long start = System.currentTimeMillis() - seconds * 1000L;
         if (lastValues != null && host.equals(lastHost) && Math.abs(start - lastStart) < START_TOLERANCE) {
            this.usedValues.putAll(lastValues);
         }

         lastHost = host;
         lastStart = start;
         lastValues = this.usedValues;
      }
   }

   // Null for an option that does not need a restart.
   String getUsedValue(String name) {
      return this.usedValues.get(name);
   }

   boolean isPending(String name, String value) {
      String usedValue = this.usedValues.get(name);
      return usedValue != null && !usedValue.equals(value);
   }
}
