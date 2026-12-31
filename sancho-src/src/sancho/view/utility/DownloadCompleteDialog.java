package sancho.view.utility;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.List;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.MenuItem;
import org.eclipse.swt.widgets.Shell;
import sancho.model.mldonkey.File;
import sancho.model.mldonkey.enums.EnumNetwork;
import sancho.view.MainWindow;
import sancho.view.utility.dialogs.DetailDialog;
import sancho.view.utility.dialogs.DialogIcon;

/** Opens when a download finishes, and lists the ones that finish while it is open. */
public class DownloadCompleteDialog extends DetailDialog {
   private final MainWindow mainWindow;
   // In the order of the list. Empty if the file is not of the eDonkey network.
   private final java.util.List<String> links = new ArrayList<>();
   private List list;

   public DownloadCompleteDialog(Shell parentShell, MainWindow mainWindow) {
      super(parentShell, SResources.getString("dlg.complete"), 560, true);
      this.mainWindow = mainWindow;
      this.setHeader(DialogIcon.CHECK, SResources.getString("dlg.complete"), "");
      this.setShellStyle(SWT.SHELL_TRIM);
      this.setBlockOnOpen(false);
      this.rememberBounds("downloadCompleteWindowBounds");
   }

   // The newest one goes first.
   public void addFile(File file) {
      this.list.add(file.getName(), 0);
      this.links.add(0, file.getEnumNetwork() == EnumNetwork.DONKEY ? file.getED2K() : "");
      String time = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(SResources.getLocale()).format(LocalTime.now());
      this.setHeading(format("dlg.history.count", String.valueOf(this.list.getItemCount())));
      this.setSubheading(format("dlg.complete.last", time));
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      this.list = new List(composite, SWT.BORDER | SWT.MULTI | SWT.H_SCROLL | SWT.V_SCROLL);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.widthHint = 100;
      gridData.heightHint = 6 * this.list.getItemHeight();
      this.list.setLayoutData(gridData);
      Menu menu = new Menu(this.list);
      MenuItem nameItem = this.createMenuItem(menu, "mi.copy", () -> String.join("\n", this.list.getSelection()));
      MenuItem linkItem = this.createMenuItem(menu, "dlg.sharedFile.copyLink", this::getSelectedLinks);
      menu.addListener(SWT.Show, event -> {
         nameItem.setEnabled(this.list.getSelectionCount() > 0);
         linkItem.setEnabled(!this.getSelectedLinks().isEmpty());
      });
      this.list.setMenu(menu);
      return composite;
   }

   private MenuItem createMenuItem(Menu menu, String labelKey, java.util.function.Supplier<String> text) {
      MenuItem item = new MenuItem(menu, SWT.PUSH);
      item.setText(SResources.getString(labelKey));
      item.setImage(SResources.getImage("copy"));
      item.addListener(SWT.Selection, event -> MainWindow.copyToClipboard(text.get()));
      return item;
   }

   private String getSelectedLinks() {
      return IntStream.of(this.list.getSelectionIndices()).mapToObj(this.links::get).filter(link -> !link.isEmpty()).collect(Collectors.joining("\n"));
   }

   public boolean close() {
      this.mainWindow.closeDownloadCompleteDialog();
      return super.close();
   }
}
