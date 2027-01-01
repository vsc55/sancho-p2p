package sancho.view.status;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import sancho.model.mldonkey.Network;
import sancho.model.mldonkey.enums.EnumNetwork;
import sancho.utility.SwissArmy;
import sancho.view.utility.SResources;

/** The networks that are enabled in the core, by name, with their servers and traffic. */
class ActiveNetworksTable extends StatusTable {
   ActiveNetworksTable(Composite parent) {
      super(parent);
      this.createColumn("stats.network", SWT.LEFT, 34);
      this.createColumn("status.servers", SWT.LEFT, 30);
      this.createColumn("status.downloaded", SWT.RIGHT, 18);
      this.createColumn("status.uploaded", SWT.RIGHT, 18);
   }

   // Null if there is no connection.
   void refresh(Network[] networks) {
      List<Network> active = networks == null
         ? List.of()
         : Arrays.stream(networks)
            .filter(network -> network.isEnabled() && !network.isVirtual())
            .sorted(Comparator.comparing(Network::getName, String.CASE_INSENSITIVE_ORDER))
            .collect(Collectors.toList());
      this.setRowCount(active.size());

      for (int i = 0; i < active.size(); i++) {
         Network network = active.get(i);
         boolean hasServers = network.hasServers() || network.hasSupernodes();
         setRow(
            this.table.getItem(i),
            network.getImage(),
            network.getName(),
            hasServers ? String.valueOf(network.numConnectedServers()) : SResources.getString("status.noServers"),
            getTraffic(network, network.getDownloaded()),
            getTraffic(network, network.getUploaded())
         );
      }
   }

   // The core only counts it for two networks, and sends 0 for the others.
   private static String getTraffic(Network network, long bytes) {
      boolean counted = network.equals(EnumNetwork.DONKEY) || network.equals(EnumNetwork.BT);
      return counted || bytes > 0 ? SwissArmy.calcStringSize(bytes) : "-";
   }
}
