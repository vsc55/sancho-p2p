package sancho.view.status;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.TableItem;
import sancho.model.mldonkey.CoreInfo.Port;
import sancho.model.mldonkey.Network;
import sancho.view.utility.SResources;

/** The ports in the settings of the core, with what each one is for. The core does not say if they can be reached. */
class PortsTable extends SortedStatusTable<Port> {
   private static final String CORE = "Core";
   // The core does not write the transport of its own ones.
   private static final List<String> TCP_SERVICES = List.of("http_port", "telnet_port", "gui_port", "gift_port");

   private Network[] networks;

   PortsTable(Composite parent) {
      super(parent, SWT.SINGLE);
      this.sortWith(this.createColumn("stats.network", SWT.LEFT, 26), Comparator.comparing(PortsTable::getNetworkName, String.CASE_INSENSITIVE_ORDER));
      this.sortWith(this.createColumn("status.service", SWT.LEFT, 42), Comparator.comparing(PortsTable::getService, String.CASE_INSENSITIVE_ORDER));
      this.sortWith(this.createColumn("status.port", SWT.RIGHT, 14), Comparator.comparingInt(Port::number));
      this.sortWith(this.createColumn("status.transport", SWT.LEFT, 18), Comparator.comparing(PortsTable::getTransport));
   }

   // Null if they are not known, or if there is no connection.
   void refresh(List<Port> ports, Network[] newNetworks) {
      this.networks = newNetworks;
      this.setItems(ports == null ? List.of() : ports);
   }

   protected void showItem(TableItem row, Port port) {
      Image image = port.network().equals(CORE) ? SResources.getImage("cabinet") : getImage(port.network(), this.networks);
      setRow(row, image, getNetworkName(port), getService(port), String.valueOf(port.number()), getTransport(port));
   }

   private static String getNetworkName(Port port) {
      return port.network().equals(CORE) ? SResources.getString("status.core") : port.network();
   }

   private static Image getImage(String name, Network[] networks) {
      return networks == null
         ? null
         : Arrays.stream(networks).filter(network -> network.getName().equals(name)).findFirst().map(Network::getImage).orElse(null);
   }

   private static String getService(Port port) {
      String key = "status.service." + port.service();
      String text = SResources.getString(key);
      return text.equals(key) ? port.service() : text;
   }

   private static String getTransport(Port port) {
      if (!port.transport().isEmpty()) {
         return port.transport().replace("+", ", ");
      } else {
         return TCP_SERVICES.contains(port.service()) ? "TCP" : "-";
      }
   }
}
