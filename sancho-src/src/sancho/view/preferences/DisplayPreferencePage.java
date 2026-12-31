package sancho.view.preferences;

import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.widgets.Composite;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.UnderlineTabRenderer;

/** The colors and fonts of Sancho. */
class DisplayPreferencePage extends CPreferencePage {
   DisplayPreferencePage() {
      super(DialogIcon.PALETTE, SResources.getString("p.node.display"), SResources.getString("p.info.local"), PreferenceLoader.getPreferenceStore());
   }

   protected void createContents(Composite parent) {
      CTabFolder tabFolder = UnderlineTabRenderer.createTabFolder(parent);
      this.createGeneralTab(createTab(this, tabFolder, DialogIcon.GEAR, "p.general"));
      this.createDownloadsTab(createSections(this, tabFolder, DialogIcon.DOWNLOAD, "l.downloads"));
      this.createSearchTab(createTab(this, tabFolder, DialogIcon.SEARCH, "tab.search"));
      this.createConsoleTab(createTab(this, tabFolder, DialogIcon.TERMINAL, "tab.console"));
      this.createGraphsTab(createTab(this, tabFolder, DialogIcon.LEVEL, "p.graphs"));
      this.createServersTab(createTab(this, tabFolder, DialogIcon.SERVER, "tab.servers"));
      this.createClientsTab(createTab(this, tabFolder, DialogIcon.USERS, "l.clients"));
      this.createChunksTab(createTab(this, tabFolder, DialogIcon.COLUMNS, "p.chunks"));
      tabFolder.setSelection(0);
   }

   private void createGeneralTab(PreferenceTab tab) {
      tab.addGroup("p.group.tables");
      tab.addCheck("displayGridLines", "p.d.general.displayGridLines");
      tab.addCheck("displayTableColors", "p.d.general.displayTableColors");
      tab.addCheck("tableAlternateBGColors", "p.d.general.tableAlternateBGColors");
      tab.addCheck("tableSortIndicator", "p.d.general.tableSortIndicator");
      tab.addCheck("followSelection", "p.d.general.followSelection");
      tab.addColors(
         "tablesBackgroundColor", "p.d.general.tablesBackgroundColor",
         "tableAlternateBGColor", "p.d.general.tableAlternateBGColor"
      );
      tab.addGroup("l.fonts");
      tab.addFont("tableFontData", "p.d.general.tableFont");
      tab.addFont("headerFontData", "p.d.general.headerFont");
      tab.addGroup("p.group.numbers");
      tab.addCheck("humanReadable", "p.d.general.humanReadable");
      tab.addCheck("maxMegabytes", "p.d.general.maxMegabytes");
      tab.addCheck("verboseNumbers", "p.d.general.verboseNumbers");
      tab.addNumber("humanReadableDecimals", "p.d.general.humanReadableDecimals", -1, 9);
      tab.addGroup("p.group.window");
      tab.addCheck("splashScreen", "p.d.general.splashScreen");
      tab.addCheck("flatInterface", "p.d.general.flatInterface");
      tab.addCheck("useGradient", "p.d.general.useGradient");
      tab.addNumber("maxMenuItems", "p.d.general.maxMenuItems", 3, 100000);
      tab.addGroup("p.group.dropBox");
      tab.addColors("dndBackgroundColor", "p.d.general.dndBackgroundColor", "dndForegroundColor", "p.d.general.dndForegroundColor");
      tab.addFont("dndFontData", "p.d.general.dndFont");
      tab.addNumber("dndWidth", "p.d.general.dndWidth", 5, 1000);
      tab.finish();
   }

   private void createDownloadsTab(PreferenceSections sections) {
      PreferenceTab colors = sections.addSection("l.colors");
      colors.addColors(
         "downloadsAvailableFileColor", "p.d.downloads.available",
         "downloadsUnAvailableFileColor", "p.d.downloads.unavailable",
         "downloadsPausedFileColor", "p.d.downloads.paused",
         "downloadsQueuedFileColor", "p.d.downloads.queued",
         "downloadsDownloadedFileColor", "p.d.downloads.downloaded",
         "downloadsContainsFakeColor", "p.d.downloads.containsFake",
         "downloadsRateAbove20FileColor", "p.d.downloads.rateAbove20",
         "downloadsRateAbove10FileColor", "p.d.downloads.rateAbove10",
         "downloadsRateAbove0FileColor", "p.d.downloads.rateAbove0"
      );
      colors.finish();
      PreferenceTab fonts = sections.addSection("l.fonts");
      fonts.addFont("downloadsPausedFontData", "p.d.downloads.pausedFontData");
      fonts.addFont("downloadsQueuedFontData", "p.d.downloads.queuedFontData");
      fonts.addFont("downloadsDownloadedFontData", "p.d.downloads.downloadedFontData");
      fonts.addFont("downloadsRateAbove20FontData", "p.d.downloads.rateAbove20FontData");
      fonts.addFont("downloadsRateAbove10FontData", "p.d.downloads.rateAbove10FontData");
      fonts.addFont("downloadsRateAbove0FontData", "p.d.downloads.rateAbove0FontData");
      fonts.finish();
   }

   private void createSearchTab(PreferenceTab tab) {
      tab.addGroup("l.colors");
      tab.addColors(
         "resultDefaultColor", "p.d.search.default",
         "resultAlreadyDownloadedColor", "p.d.search.alreadyDownloaded",
         "resultFakeColor", "p.d.search.fake"
      );
      tab.addGroup("p.group.formats");
      tab.withHelp("p.help.searchFormats").addText("searchFormats", "p.d.search.formats");
      tab.finish();
   }

   private void createConsoleTab(PreferenceTab tab) {
      tab.addGroup("l.colors");
      tab.addColors(
         "consoleBackground", "p.d.console.background",
         "consoleForeground", "p.d.console.foreground",
         "consoleInputBackground", "p.d.console.inputBackground",
         "consoleInputForeground", "p.d.console.inputForeground",
         "consoleHighlight", "p.d.console.highlight",
         "consoleWarning", "p.d.console.warning",
         "consoleError", "p.d.console.error"
      );
      tab.addGroup("l.fonts");
      tab.addFont("consoleFontData", "p.d.console.font");
      tab.addCheck("consoleUnderlineURLs", "p.d.console.underlineURLs");
      tab.finish();
   }

   private void createGraphsTab(PreferenceTab tab) {
      tab.addGroup("l.colors");
      tab.addColors(
         "graphBackgroundColor", "p.d.graphs.background",
         "graphGridColor", "p.d.graphs.grid",
         "graphTextColor", "p.d.graphs.text",
         "networkEnabledColor", "p.d.stats.networkEnabled",
         "graphUploadsColor1", "p.d.graphs.uploads1",
         "graphUploadsColor2", "p.d.graphs.uploads2",
         "graphDownloadsColor1", "p.d.graphs.downloads1",
         "graphDownloadsColor2", "p.d.graphs.downloads2",
         "graphLabelBackgroundColor", "p.d.graphs.labelBackground",
         "graphLabelTextColor", "p.d.graphs.labelText",
         "graphLabelLineColor", "p.d.graphs.labelLine"
      );
      tab.finish();
   }

   private void createServersTab(PreferenceTab tab) {
      tab.addGroup("l.colors");
      tab.addColors(
         "serverConnectedColor", "p.d.server.connected",
         "serverConnectingColor", "p.d.server.connecting",
         "serverDisconnectedColor", "p.d.server.disconnected",
         "addrBlockedColor", "p.d.general.addrBlockedColor"
      );
      tab.finish();
   }

   private void createClientsTab(PreferenceTab tab) {
      tab.addGroup("l.colors");
      tab.addColors(
         "clientsConnectedColor", "p.d.clients.connectedColor",
         "clientsDisconnectedColor", "p.d.clients.disconnectedColor",
         "clientsHasFilesColor", "p.d.clients.hasFilesColor"
      );
      tab.finish();
   }

   private void createChunksTab(PreferenceTab tab) {
      tab.addGroup("l.file");
      this.addChunkColors(tab, "fileCColor1", "fileCColor2", "fileCColor3", "fileAColor0", "fileIRGB");
      tab.addGroup("l.client");
      this.addChunkColors(tab, "clientCColor2", "clientAColor0", "clientAColor1", "clientAColor2");
      tab.addGroup("dlg.chunks.progress");
      this.addChunkColors(tab, "progress1", "progress2", "text");
      tab.finish();
   }

   private void addChunkColors(PreferenceTab tab, String... names) {
      String[] namesAndKeys = new String[names.length * 2];

      for (int i = 0; i < names.length; i++) {
         namesAndKeys[2 * i] = "chunk" + names[i].substring(0, 1).toUpperCase() + names[i].substring(1);
         namesAndKeys[2 * i + 1] = "dlg.chunks." + names[i];
      }

      tab.addColors(namesAndKeys);
   }
}
