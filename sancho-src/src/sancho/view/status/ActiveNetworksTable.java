package sancho.view.status;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import sancho.model.mldonkey.Network;
import sancho.model.mldonkey.enums.EnumNetwork;
import sancho.utility.SwissArmy;
import sancho.view.utility.SResources;

/** The networks that are enabled in the core, by name, with their servers and traffic. */
class ActiveNetworksTable extends SortedStatusTable<Network> {
   ActiveNetworksTable(Composite parent) {
      super(parent, SWT.SINGLE);
      Comparator<Network> byName = Comparator.comparing(Network::getName, String.CASE_INSENSITIVE_ORDER);
      TableColumn nameColumn = this.createColumn("stats.network", SWT.LEFT, 34);
      this.sortWith(nameColumn, byName);
      this.sortWith(this.createColumn("status.servers", SWT.LEFT, 30), Comparator.comparingInt(ActiveNetworksTable::countServers));
      this.sortWith(this.createColumn("status.downloaded", SWT.RIGHT, 18), Comparator.comparingLong(Network::getDownloaded));
      this.sortWith(this.createColumn("status.uploaded", SWT.RIGHT, 18), Comparator.comparingLong(Network::getUploaded));
      this.setOrder(nameColumn, byName, true);
   }

   // Null if there is no connection.
   void refresh(Network[] networks) {
      this.setItems(
         networks == null ? List.of() : Arrays.stream(networks).filter(network -> network.isEnabled() && !network.isVirtual()).toList()
      );
   }

   protected void showItem(TableItem row, Network network) {
      int servers = countServers(network);
      setRow(
         row,
         network.getImage(),
         network.getName(),
         servers < 0 ? SResources.getString("status.noServers") : String.valueOf(servers),
         getTraffic(network, network.getDownloaded()),
         getTraffic(network, network.getUploaded())
      );
   }

   // -1 if the network does not use them.
   private static int countServers(Network network) {
      return network.hasServers() || network.hasSupernodes() ? network.numConnectedServers() : -1;
   }

   // The core only counts it for two networks, and sends 0 for the others.
   private static String getTraffic(Network network, long bytes) {
      boolean counted = network.equals(EnumNetwork.DONKEY) || network.equals(EnumNetwork.BT);
      return counted || bytes > 0 ? SwissArmy.calcStringSize(bytes) : "-";
   }
}
