package sancho.view.status;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.jface.layout.TableColumnLayout;
import org.eclipse.jface.viewers.ColumnWeightData;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import sancho.model.mldonkey.Network;
import sancho.model.mldonkey.enums.EnumNetwork;
import sancho.utility.SwissArmy;
import sancho.view.utility.SResources;

/** The networks that are enabled in the core, by name, with their servers and traffic. */
public class ActiveNetworksTable {
   private static final int MINIMUM_ROWS = 4;
   private static final int MINIMUM_WIDTH = 480;
   private final Table table;

   public ActiveNetworksTable(Composite parent) {
      Composite area = new Composite(parent, SWT.NONE);
      TableColumnLayout layout = new TableColumnLayout();
      area.setLayout(layout);
      this.table = new Table(area, SWT.BORDER | SWT.FULL_SELECTION | SWT.V_SCROLL);
      this.table.setHeaderVisible(true);
      this.createColumn(layout, "stats.network", SWT.LEFT, 34);
      this.createColumn(layout, "status.servers", SWT.LEFT, 30);
      this.createColumn(layout, "status.downloaded", SWT.RIGHT, 18);
      this.createColumn(layout, "status.uploaded", SWT.RIGHT, 18);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.widthHint = MINIMUM_WIDTH;
      gridData.heightHint = this.table.getHeaderHeight() + MINIMUM_ROWS * this.table.getItemHeight() + 2 * this.table.getBorderWidth();
      area.setLayoutData(gridData);
   }

   private void createColumn(TableColumnLayout layout, String textKey, int alignment, int weight) {
      TableColumn column = new TableColumn(this.table, alignment);
      column.setText(SResources.getString(textKey));
      layout.setColumnData(column, new ColumnWeightData(weight, 60));
   }

   // Null if there is no connection.
   public void refresh(Network[] networks) {
      List<Network> active = networks == null
         ? List.of()
         : Arrays.stream(networks)
            .filter(network -> network.isEnabled() && !network.isVirtual())
            .sorted(Comparator.comparing(Network::getName, String.CASE_INSENSITIVE_ORDER))
            .collect(Collectors.toList());

      if (active.size() != this.table.getItemCount()) {
         this.table.setItemCount(active.size());
      }

      for (int i = 0; i < active.size(); i++) {
         Network network = active.get(i);
         TableItem item = this.table.getItem(i);
         Image image = network.getImage();
         if (item.getImage() != image) {
            item.setImage(image);
         }

         setText(item, 0, network.getName());
         boolean hasServers = network.hasServers() || network.hasSupernodes();
         setText(item, 1, hasServers ? String.valueOf(network.numConnectedServers()) : SResources.getString("status.noServers"));
         setText(item, 2, getTraffic(network, network.getDownloaded()));
         setText(item, 3, getTraffic(network, network.getUploaded()));
      }
   }

   // The core only counts it for two networks, and sends 0 for the others.
   private static String getTraffic(Network network, long bytes) {
      boolean counted = network.equals(EnumNetwork.DONKEY) || network.equals(EnumNetwork.BT);
      return counted || bytes > 0 ? SwissArmy.calcStringSize(bytes) : "-";
   }

   private static void setText(TableItem item, int column, String text) {
      if (!item.getText(column).equals(text)) {
         item.setText(column, text);
      }
   }
}
