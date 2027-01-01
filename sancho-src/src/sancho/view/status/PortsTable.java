package sancho.view.status;

import java.util.Arrays;
import java.util.List;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import sancho.model.mldonkey.CoreInfo.Port;
import sancho.model.mldonkey.Network;
import sancho.view.utility.SResources;

/** The ports in the settings of the core, with what each one is for. The core does not say if they can be reached. */
class PortsTable extends StatusTable {
   private static final String CORE = "Core";
   // The core does not write the transport of its own ones.
   private static final List<String> TCP_SERVICES = List.of("http_port", "telnet_port", "gui_port", "gift_port");

   PortsTable(Composite parent) {
      super(parent);
      this.createColumn("stats.network", SWT.LEFT, 26);
      this.createColumn("status.service", SWT.LEFT, 42);
      this.createColumn("status.port", SWT.RIGHT, 14);
      this.createColumn("status.transport", SWT.LEFT, 18);
   }

   // Null if they are not known, or if there is no connection.
   void refresh(List<Port> ports, Network[] networks) {
      List<Port> shown = ports == null ? List.of() : ports;
      this.setRowCount(shown.size());

      for (int i = 0; i < shown.size(); i++) {
         Port port = shown.get(i);
         boolean ofCore = port.network().equals(CORE);
         setRow(
            this.table.getItem(i),
            ofCore ? SResources.getImage("cabinet") : getImage(port.network(), networks),
            ofCore ? SResources.getString("status.core") : port.network(),
            getService(port.service()),
            String.valueOf(port.number()),
            getTransport(port)
         );
      }
   }

   private static Image getImage(String name, Network[] networks) {
      return networks == null
         ? null
         : Arrays.stream(networks).filter(network -> network.getName().equals(name)).findFirst().map(Network::getImage).orElse(null);
   }

   private static String getService(String service) {
      String key = "status.service." + service;
      String text = SResources.getString(key);
      return text.equals(key) ? service : text;
   }

   private static String getTransport(Port port) {
      if (!port.transport().isEmpty()) {
         return port.transport().replace("+", ", ");
      } else {
         return TCP_SERVICES.contains(port.service()) ? "TCP" : "-";
      }
   }
}
