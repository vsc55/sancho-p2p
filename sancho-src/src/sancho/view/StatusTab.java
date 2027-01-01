package sancho.view;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CLabel;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.RowLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import sancho.core.CoreFactory;
import sancho.core.ICore;
import sancho.core.Sancho;
import sancho.model.mldonkey.ClientStats;
import sancho.model.mldonkey.CoreInfo;
import sancho.model.mldonkey.DiskSpace;
import sancho.model.mldonkey.Option;
import sancho.utility.MyObservable;
import sancho.utility.MyObserver;
import sancho.utility.SwissArmy;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.status.CoreDetailsDialog;
import sancho.view.status.StatusPages;
import sancho.view.status.StatusTile;
import sancho.view.utility.AbstractTab;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;

/** How the core is: its version, speeds, totals, networks, disks and ports, and the notices of the status bar. */
public class StatusTab extends AbstractTab implements MyObserver {
   private static final int MARGIN = 16;
   private static final String KBS = "KB/s";
   // For the times and for the disks, which do not arrive by themselves.
   private static final int REFRESH_MILLISECONDS = 30000;
   private static final RGB BLUE = new RGB(31, 111, 191);
   private final AtomicBoolean refreshPending = new AtomicBoolean();
   private final Runnable refreshTimer = this::refreshRegularly;
   private Color headerGray;
   private Color headerAmber;
   private Canvas disc;
   private CLabel nameLabel;
   private Composite factsRow;
   private CLabel addressLabel;
   private CLabel versionLabel;
   private CLabel protocolLabel;
   private CLabel uptimeLabel;
   private CLabel diskLabel;
   private Button detailsButton;
   private ScrolledComposite scrolledComposite;
   private Composite body;
   private Composite warningPanel;
   private Label warningLabel;
   private StatusTile downTile;
   private StatusTile upTile;
   private StatusTile downloadsTile;
   private StatusTile uploadsTile;
   private Composite totalsRow;
   private Label downloadedLabel;
   private Label uploadedLabel;
   private StatusPages pages;
   private CoreInfo coreInfo;

   public StatusTab(MainWindow mainWindow, String name) {
      super(mainWindow, name);
      this.onConnect();
   }

   protected void createContents(Composite parent) {
      Composite composite = new Composite(parent, SWT.NONE);
      composite.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 0, false));
      this.createHeader(composite);
      new Label(composite, SWT.SEPARATOR | SWT.HORIZONTAL).setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      this.scrolledComposite = new ScrolledComposite(composite, SWT.H_SCROLL | SWT.V_SCROLL);
      this.scrolledComposite.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
      this.scrolledComposite.setExpandHorizontal(true);
      this.scrolledComposite.setExpandVertical(true);
      this.body = new Composite(this.scrolledComposite, SWT.NONE);
      this.body.setLayout(WidgetFactory.createGridLayout(1, MARGIN, 14, 0, 12, false));
      this.createWarning();
      this.createTiles();
      this.createTotals();
      this.pages = new StatusPages(this.body, this.getMainWindow().getNoticeHistory());
      this.scrolledComposite.setContent(this.body);
      this.fitBody();
   }

   private static Font getBoldFont() {
      return JFaceResources.getFontRegistry().getBold(JFaceResources.DEFAULT_FONT);
   }

   private void createHeader(Composite parent) {
      Composite header = new Composite(parent, SWT.NONE);
      header.setLayout(WidgetFactory.createGridLayout(3, MARGIN, 10, 12, 0, false));
      header.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      Color background = header.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND);
      Color foreground = header.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND);
      header.setBackground(background);
      header.setForeground(foreground);
      header.setBackgroundMode(SWT.INHERIT_DEFAULT);
      this.disc = HeaderDialog.createDisc(header, HeaderDialog.Tone.NORMAL, DialogIcon.SERVER);
      // This label shortens a name that does not fit.
      this.nameLabel = new CLabel(header, SWT.NONE);
      this.nameLabel.setMargins(0, 0, 0, 0);
      this.nameLabel.setBackground(background);
      this.nameLabel.setForeground(foreground);
      this.nameLabel.setFont(JFaceResources.getHeaderFont());
      this.nameLabel.setLayoutData(WidgetFactory.createGridData(GridData.FILL_HORIZONTAL, 100, SWT.DEFAULT));
      this.detailsButton = new Button(header, SWT.PUSH);
      this.detailsButton.setText(SResources.getString("status.showDetails"));
      this.detailsButton.setImage(SResources.getImage("info"));
      this.detailsButton.setLayoutData(new GridData(SWT.END, SWT.CENTER, false, false, 1, 2));
      this.detailsButton.addListener(SWT.Selection, event -> new CoreDetailsDialog(this.detailsButton.getShell()).open());
      this.factsRow = new Composite(header, SWT.NONE);
      RowLayout factsLayout = WidgetFactory.createRowLayout(true, true, false, SWT.HORIZONTAL, 0, 0, 0, 0, 16);
      factsLayout.center = true;
      this.factsRow.setLayout(factsLayout);
      this.factsRow.setLayoutData(WidgetFactory.createGridData(GridData.FILL_HORIZONTAL, 100, SWT.DEFAULT));
      Color gray = HeaderDialog.mix(foreground, background, 65);
      this.addressLabel = this.createHeaderFact(background, gray);
      this.versionLabel = this.createHeaderFact(background, gray);
      this.protocolLabel = this.createHeaderFact(background, gray);
      this.uptimeLabel = this.createHeaderFact(background, gray);
      this.diskLabel = this.createHeaderFact(background, gray);
      this.headerGray = gray;
      this.headerAmber = HeaderDialog.Tone.WARNING.getColor(background);
   }

   private CLabel createHeaderFact(Color background, Color foreground) {
      CLabel label = new CLabel(this.factsRow, SWT.NONE);
      label.setMargins(0, 0, 0, 0);
      label.setBackground(background);
      label.setForeground(foreground);
      return label;
   }

   private void createWarning() {
      Color background = this.body.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND);
      Color amber = HeaderDialog.Tone.WARNING.getColor(background);
      this.warningPanel = new Composite(this.body, SWT.NONE);
      this.warningPanel.setLayout(WidgetFactory.createGridLayout(2, 14, 10, 12, 2, false));
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.exclude = true;
      this.warningPanel.setLayoutData(gridData);
      this.warningPanel.setVisible(false);
      this.warningPanel.setBackground(HeaderDialog.mix(amber, background, 12));
      this.warningPanel.setBackgroundMode(SWT.INHERIT_DEFAULT);
      this.warningPanel.setForeground(this.body.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND));
      StatusTile.addBorder(this.warningPanel, HeaderDialog.mix(amber, background, 55));
      ((GridData)DialogIcon.WARNING.createCanvas(this.warningPanel, 24, amber).getLayoutData()).verticalSpan = 2;
      Label title = new Label(this.warningPanel, SWT.NONE);
      title.setText(HeaderDialog.escape(SResources.getString("sl.disk.core")));
      title.setFont(getBoldFont());
      title.setForeground(amber);
      this.warningLabel = new Label(this.warningPanel, SWT.WRAP);
      this.warningLabel.setForeground(this.warningPanel.getForeground());
      this.warningLabel.setLayoutData(WidgetFactory.createGridData(GridData.FILL_HORIZONTAL, 300, SWT.DEFAULT));
   }

   private void createTiles() {
      Composite tiles = new Composite(this.body, SWT.NONE);
      tiles.setLayout(WidgetFactory.createGridLayout(4, 0, 0, 12, 0, true));
      tiles.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      Color background = this.body.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND);
      Color gray = HeaderDialog.mix(this.body.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND), background, 75);
      this.downTile = new StatusTile(tiles, DialogIcon.DOWN, HeaderDialog.Tone.NORMAL.getColor(background), SResources.getString("status.down"));
      this.upTile = new StatusTile(tiles, DialogIcon.UP, new Color(BLUE), SResources.getString("status.up"));
      this.downloadsTile = new StatusTile(tiles, DialogIcon.MIRROR, gray, SResources.getString("status.downloads"));
      this.uploadsTile = new StatusTile(tiles, DialogIcon.SHARE, gray, SResources.getString("status.uploads"));
   }

   private void createTotals() {
      this.totalsRow = new Composite(this.body, SWT.NONE);
      this.totalsRow.setLayout(WidgetFactory.createRowLayout(true, true, false, SWT.HORIZONTAL, 0, 0, 0, 0, 6));
      this.totalsRow.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      this.createTotalLabel("status.total", false);
      this.createTotalLabel("status.downloaded", true);
      this.downloadedLabel = this.createTotalValue();
      this.createTotalLabel("status.uploaded", true);
      this.uploadedLabel = this.createTotalValue();
   }

   private void createTotalLabel(String key, boolean separated) {
      if (separated) {
         new Label(this.totalsRow, SWT.NONE).setText("  ");
      }

      Label label = new Label(this.totalsRow, SWT.NONE);
      label.setText(HeaderDialog.escape(SResources.getString(key)));
      label.setForeground(HeaderDialog.mix(this.body.getForeground(), this.body.getBackground(), 70));
   }

   private Label createTotalValue() {
      Label label = new Label(this.totalsRow, SWT.NONE);
      label.setFont(getBoldFont());
      return label;
   }

   public void onConnect() {
      super.onConnect();
      if (Sancho.hasCollectionFactory()) {
         this.getCore().getClientStats().addObserver(this);
         this.getCore().getNetworkCollection().addObserver(this);
         this.coreInfo = new CoreInfo(this.getCore().getConsoleMessage(), this::refreshLater);
         this.pages.setCoreInfo(this.coreInfo);
      }

      this.ask();
      this.refresh();
   }

   public void onDisconnect() {
      super.onDisconnect();
      this.coreInfo = null;
      this.pages.setCoreInfo(null);
      this.refresh();
   }

   public void setActive() {
      super.setActive();
      this.pages.setFocus();
      this.refreshRegularly();
   }

   private void refreshRegularly() {
      if (this.isActive() && !this.body.isDisposed()) {
         this.body.getDisplay().timerExec(REFRESH_MILLISECONDS, this.refreshTimer);
         this.ask();
         this.refresh();
      }
   }

   private void ask() {
      if (this.isActive() && this.coreInfo != null) {
         this.coreInfo.getStartTime().askIfOlderThan(Long.MAX_VALUE);
         this.pages.ask();
      }
   }

   // Opens the notices that the status bar has shown.
   public void showNotices() {
      this.pages.showNotices();
   }

   public void dispose() {
      if (Sancho.hasCollectionFactory()) {
         this.getCore().getClientStats().deleteObserver(this);
         this.getCore().getNetworkCollection().deleteObserver(this);
      }

      super.dispose();
   }

   public void update(MyObservable observable, Object value, int flags) {
      this.refreshLater();
   }

   private void refreshLater() {
      if (this.isActive() && !this.body.isDisposed() && this.refreshPending.compareAndSet(false, true)) {
         this.body.getDisplay().asyncExec(() -> {
            this.refreshPending.set(false);
            this.refresh();
         });
      }
   }

   // Only what has changed is written, because the core sends its statistics every second.
   public void refresh() {
      if (!this.isActive() || this.body.isDisposed()) {
         return;
      }

      boolean connected = Sancho.hasCollectionFactory();
      this.detailsButton.setEnabled(connected);
      this.refreshHeader(connected);
      this.refreshTiles(connected ? this.getCore().getClientStats() : null);
      Set<DiskSpace.Problem> problems = connected ? getDiskProblems() : Set.of();
      CoreInfo.Volume volume = this.getFullestVolume();
      this.pages.refresh(connected ? this.getCore().getNetworkCollection().getNetworks() : null, !problems.isEmpty() || volume != null && volume.isLow());
      this.refreshWarning(problems);
   }

   // Null if it is not known.
   private CoreInfo.Volume getFullestVolume() {
      List<CoreInfo.Volume> volumes = this.coreInfo == null ? null : this.coreInfo.getVolumes().getAnswer();
      return volumes == null
         ? null
         : volumes.stream().filter(CoreInfo.Volume::isKnown).min(Comparator.comparingInt(CoreInfo.Volume::percentFree)).orElse(null);
   }

   private static Set<DiskSpace.Problem> getDiskProblems() {
      return Sancho.getCore().getConsoleMessage().getDiskSpace().getProblems();
   }

   private void refreshHeader(boolean connected) {
      boolean changed;
      if (this.disc.getEnabled() != connected) {
         this.disc.setEnabled(connected);
         this.disc.redraw();
      }

      if (connected) {
         CoreFactory factory = Sancho.getCoreFactory();
         ICore core = this.getCore();
         setText(this.nameLabel, factory.getDescription());
         changed = setText(this.addressLabel, factory.getHostname() + ":" + factory.getPort());
         changed |= setText(this.versionLabel, core.getCoreVersion().isEmpty() ? "" : "MLDonkey " + core.getCoreVersion());
         changed |= setText(this.protocolLabel, HeaderDialog.format("status.protocol", String.valueOf(core.getProtocol())));
         Long startTime = this.coreInfo == null ? null : this.coreInfo.getStartTime().getAnswer();
         changed |= setText(this.uptimeLabel, startTime == null ? "" : HeaderDialog.format("status.uptime", getUptime(startTime)));
         changed |= this.refreshDiskLabel(!getDiskProblems().isEmpty(), this.getFullestVolume());
      } else {
         setText(this.nameLabel, SResources.getString("l.disconnected"));
         changed = setText(this.addressLabel, "") | setText(this.versionLabel, "") | setText(this.protocolLabel, "");
         changed |= setText(this.uptimeLabel, "") | setText(this.diskLabel, "");
         this.diskLabel.setImage(null);
      }

      if (changed) {
         // The header can need another height.
         this.factsRow.layout(true);
         this.factsRow.requestLayout();
      }
   }

   // The space that is left in the fullest disk, or the notices of the core if it is not known.
   private boolean refreshDiskLabel(boolean full, CoreInfo.Volume volume) {
      boolean warning = full || volume != null && volume.isLow();
      String image = warning ? "warning" : volume == null ? "check" : null;
      this.diskLabel.setForeground(warning ? this.headerAmber : this.headerGray);
      this.diskLabel.setImage(image == null ? null : SResources.getImage(image));
      if (full) {
         return setText(this.diskLabel, SResources.getString("sl.disk.full"));
      }

      return setText(
         this.diskLabel, volume == null ? SResources.getString("status.diskOk") : HeaderDialog.format("status.diskFree", String.valueOf(volume.percentFree()))
      );
   }

   private static String getUptime(long startTime) {
      long minutes = Math.max(0, System.currentTimeMillis() - startTime) / 60000;
      return minutes < 1 ? SwissArmy.calcUptime(startTime) : SwissArmy.calcStringOfSecondsFull(minutes * 60);
   }

   private static boolean setText(CLabel label, String text) {
      String escaped = HeaderDialog.escape(text);
      if (escaped.equals(label.getText())) {
         return false;
      }

      label.setText(escaped);
      return true;
   }

   private void refreshTiles(ClientStats stats) {
      if (stats == null) {
         this.downTile.clear();
         this.upTile.clear();
         this.downloadsTile.clear();
         this.uploadsTile.clear();
         this.setTotals("-", "-");
      } else {
         this.showRate(this.downTile, stats.getTcpDownloadRate(), "max_hard_download_rate");
         this.showRate(this.upTile, stats.getTcpUploadRate(), "max_hard_upload_rate");
         long unsaved = stats.getNumDownloadedFiles();
         this.downloadsTile.setValue(
            String.valueOf(this.getCore().getFileCollection().countDownloading()),
            SResources.getString("status.active"),
            HeaderDialog.format(
               unsaved > 0 ? "status.listedUnsaved" : "status.listed", String.valueOf(stats.getNumDownloadingFiles()), String.valueOf(unsaved)
            )
         );
         // Without that preference, nobody asks the core for them.
         boolean known = PreferenceLoader.loadBoolean("pollUploaders");
         this.uploadsTile.setValue(
            known ? String.valueOf(this.getCore().getClientCollection().countUploaders()) : "-",
            known ? SResources.getString("status.active") : "",
            HeaderDialog.format("status.sharedFiles", String.valueOf(stats.getNumSharedFiles()))
         );
         this.setTotals(SwissArmy.calcStringSize(stats.getDownloadCounter()), SwissArmy.calcStringSize(stats.getUploadCounter()));
      }
   }

   // The same speed as in the status bar.
   private void showRate(StatusTile tile, float rate, String limitOption) {
      int limit = this.getLimit(limitOption);
      String detail = limit > 0 ? HeaderDialog.format("status.limit", limit + " " + KBS) : limit == 0 ? SResources.getString("status.noLimit") : "";
      tile.setValue(ClientStats.toKBs(rate, true), KBS, detail);
      tile.setMeter(limit > 0 ? rate / limit : -1);
   }

   // -1 if it is not known.
   private int getLimit(String optionName) {
      Option option = (Option)this.getCore().getOptionCollection().get(optionName);

      try {
         return option == null ? -1 : Integer.parseInt(option.getValue().trim());
      } catch (NumberFormatException exception) {
         return -1;
      }
   }

   private void setTotals(String downloaded, String uploaded) {
      if (!this.downloadedLabel.getText().equals(downloaded) || !this.uploadedLabel.getText().equals(uploaded)) {
         this.downloadedLabel.setText(downloaded);
         this.uploadedLabel.setText(uploaded);
         this.totalsRow.layout(true);
      }
   }

   private void refreshWarning(Set<DiskSpace.Problem> problems) {
      String text = problems.stream().map(problem -> SResources.getString(problem.getTextKey())).collect(Collectors.joining("\n"));
      GridData gridData = (GridData)this.warningPanel.getLayoutData();
      if (!this.warningLabel.getText().equals(text) || gridData.exclude != problems.isEmpty()) {
         this.warningLabel.setText(text);
         gridData.exclude = problems.isEmpty();
         this.warningPanel.setVisible(!gridData.exclude);
         this.body.layout(true, true);
         this.fitBody();
      }
   }

   private void fitBody() {
      this.scrolledComposite.setMinSize(this.body.computeSize(SWT.DEFAULT, SWT.DEFAULT));
   }
}
