package sancho.view.preferences;

import java.io.File;
import java.io.FilenameFilter;
import java.security.CodeSource;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.widgets.Composite;
import sancho.core.Sancho;
import sancho.utility.VersionInfo;
import sancho.view.utility.SResources;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.UnderlineTabRenderer;

/** How Sancho works. */
class RootPreferencePage extends CPreferencePage {
   RootPreferencePage() {
      super(DialogIcon.GEAR, SResources.getString("p.node.main"), SResources.getString("p.info.local"), PreferenceLoader.getPreferenceStore());
   }

   protected void createContents(Composite parent) {
      CTabFolder tabFolder = UnderlineTabRenderer.createTabFolder(parent);
      this.createGeneralTab(createTab(this, tabFolder, DialogIcon.GEAR, "p.general"));
      this.createDownloadsTab(createSections(this, tabFolder, DialogIcon.DOWNLOAD, "l.downloads"));
      this.createSearchTab(createTab(this, tabFolder, DialogIcon.SEARCH, "tab.search"));
      this.createConsoleTab(createTab(this, tabFolder, DialogIcon.TERMINAL, "tab.console"));
      this.createStatisticsTab(createTab(this, tabFolder, DialogIcon.LEVEL, "tab.statistics"));
      this.createServersTab(createTab(this, tabFolder, DialogIcon.SERVER, "tab.servers"));
      this.createRoomsTab(createTab(this, tabFolder, DialogIcon.CHAT, "tab.rooms"));
      this.createWebBrowserTab(createSections(this, tabFolder, DialogIcon.GLOBE, "l.browser"));
      tabFolder.setSelection(0);
   }

   private void createGeneralTab(PreferenceTab tab) {
      tab.addGroup("hm.ownCore");
      tab.addInfo("hm.ownCoreText");
      tab.withHelp("p.help.ownCore").addProgram("coreExecutable", "hm.program");
      tab.addNumber("killSpawnedCoreDelay", "p.r.general.killSpawnedCoreDelay", 1, 1000);
      tab.addCheck("killSpawnedCoreOnExit", "p.r.general.killSpawnedCoreOnExit");
      tab.addGroup("hm.step.connection");
      tab.addNumber("connectionTimeout", "p.r.general.connectionTimeout", 1, 10000);
      tab.addNumber("autoReconnectDelay", "p.r.general.autoReconnectDelay", 1, 10000);
      tab.addCheck("autoReconnect", "p.r.general.autoReconnect");
      tab.addCheck("hostManagerOnStart", "p.r.general.hostManagerOnStart");
      tab.addCheck("useLastFile", "p.r.general.useLastFile");
      tab.addCheck("killCoreOnExit", "p.r.general.killCoreOnExit");
      tab.addGroup("p.group.window");
      if (VersionInfo.hasTray()) {
         tab.addCheck("systrayEnabled", "p.r.general.systrayEnabled");
         tab.addCheck("systraySingleClick", "p.r.general.systraySingleClick");
         tab.addCheck("minimizeOnClose", "p.r.general.systrayOnClose");
         tab.addCheck("systrayOnMinimize", "p.r.general.systrayOnMinimize");
         tab.addCheck("windowStartTray", "p.r.general.startTray");
         tab.addCheck("systemNotices", "p.r.general.systemNotices");
      }

      tab.addCheck("windowStartMinimized", "p.r.general.startMinimized");
      tab.addCheck("allowMultipleInstances", "p.r.general.multipleInstances");
      tab.addGroup("p.group.versions");
      PreferenceField.Check versionCheck = tab.addCheck("versionCheck", "p.r.general.versionCheck");
      versionCheck.whenChanged(tab.addCheck("versionCheckPopup", "p.r.general.versionCheckPopup")::setEnabled);
      tab.addGroup("p.group.language");
      this.addLanguage(tab);
      tab.finish();
   }

   // The name of each language is in that language.
   private void addLanguage(PreferenceTab tab) {
      List<String> values = new ArrayList<>(List.of(""));
      List<String> texts = new ArrayList<>(List.of("English"));

      for (String code : getLocales()) {
         Locale locale = Locale.forLanguageTag(code.replace('_', '-'));
         String name = locale.getDisplayName(locale);
         values.add(code);
         texts.add(name.isEmpty() ? code : code + " - " + name);
      }

      tab.withHelp("p.help.locale").addChoice("locale", "p.r.general.locale", values.toArray(new String[0]), texts.toArray(new String[0]));
   }

   private void createDownloadsTab(PreferenceSections sections) {
      this.createDownloadsGeneral(sections.addSection("p.general"));
      this.createPreview(sections.addSection("p.section.preview"));
      this.createExplorer(sections.addSection("p.explorer"));
      this.createWebServices(sections.addSection("mi.webServices"));
   }

   private void createDownloadsGeneral(PreferenceTab tab) {
      tab.addGroup("p.group.update");
      tab.addNumber("updateDelay", "p.r.downloads.updateDelay", 0, 600);
      tab.addNumber("requestFileInfoDelay", "p.r.downloads.requestFileInfoDelay", 0, 99999);
      tab.addNumber("pollDelay", "p.r.downloads.pollDelay", 1, 600);
      tab.addCheck("pollUpStats", "p.r.downloads.pollUpstats");
      tab.addInfo("p.delayInfo");
      tab.addGroup("p.group.table");
      String preview = SResources.getString("m.d.preview");
      tab.withHelp("p.help.doubleClick").addChoice(
         "dlFileDoubleClick",
         "p.r.downloads.fileDoubleClick",
         new String[]{"0", "1", "2"},
         new String[]{SResources.getString("l.expandBranch"), preview, preview + " (OS)"}
      );
      tab.addNumber("dlPercentDecimals", "p.r.downloads.percentDecimals", 0, 5);
      tab.addNumber("dlRateDecimals", "p.r.downloads.rateDecimals", 0, 5);
      tab.addNumber("maxChunkGraphLength", "p.r.downloads.maxChunkGraphLength", 0, 50000);
      tab.addCheck("displayChunkGraphs", "p.r.downloads.displayChunkGraphs");
      tab.addCheck("displayChunkGraphPercent", "p.r.downloads.displayChunkGraphPercent");
      tab.addCheck("maintainSortOrder", "p.r.downloads.maintainSortOrder");
      tab.addCheck("dlIndicateFakes", "p.r.downloads.indicateFakes");
      tab.addCheck("tableCellEditors", "p.r.downloads.tableCellEditors");
      tab.addCheck("dragAndDrop", "p.r.downloads.dragAndDrop");
      tab.addCheck("mldonkey.InterestedInSources", "p.r.downloads.interestedInSources");
      tab.addGroup("p.group.completed");
      tab.addCheck("downloadCompleteDialog", "p.r.downloads.downloadCompleteDialog");
      tab.addCheck("downloadCompleteLog", "p.r.downloads.downloadCompleteLog");
      tab.finish();
   }

   private void createPreview(PreferenceTab tab) {
      tab.addInfo("p.previewInfo");
      tab.withHelp("p.help.preview").addProgram("previewExecutable", "p.r.downloads.previewExecutable");
      tab.withHelp("p.help.previewTemp").addFolder("previewWorkingDirectory", "p.r.downloads.previewWorkingDirectory");
      tab.withHelp("p.help.previewFolder").addFolder("previewDownloadDirectory", "p.r.downloads.previewDownloadDirectory");
      tab.withHelp("p.help.previewHttp").addCheck("previewUseHttp", "p.r.downloads.previewUseHttp");
      tab.addInfo("p.previewHttpInfo");
      this.addField(new PreviewProgramsField(tab, this.getStore()));
      tab.finish();
   }

   private void createExplorer(PreferenceTab tab) {
      tab.addInfo("p.explorerInfo");
      tab.withHelp("p.help.explorer").addProgram("explorerExecutable", "p.r.downloads.explorerExecutable");
      tab.withHelp("p.help.explorerFolder").addFolder("explorerOpenFolder", "p.r.downloads.explorerOpenFolder");
      tab.finish();
   }

   private void createWebServices(PreferenceTab tab) {
      tab.withHelp("p.help.webServices").addInfo("p.webServicesInfo");

      for (int i = 1; i < 6; i++) {
         tab.addPair(String.valueOf(i), "webServiceName" + i, "p.r.downloads.webservice.name", "webServiceURL" + i, "p.r.downloads.webservice.url");
      }

      tab.finish();
   }

   private void createSearchTab(PreferenceTab tab) {
      tab.addCheck("searchForceDownload", "p.r.search.forceDownload");
      tab.addCheck("searchFilterPornography", "p.r.search.filterPornography");
      tab.addCheck("searchFilterProfanity", "p.r.search.filterProfanity");
      tab.addCheck("searchTooltips", "p.r.search.tooltips");
      tab.addCheck("searchTooltipsOffset", "p.r.search.tooltipsOffset");
      tab.addCheck("searchSaveEntries", "p.r.search.saveEntries");
      tab.finish();
   }

   private void createConsoleTab(PreferenceTab tab) {
      tab.addNumber("consoleMaxLines", "p.r.console.maxLines", 25, 10000);
      tab.addCheck("consoleProposeCommands", "p.r.console.proposeCommands");
      tab.addGroup("l.toolItems");
      tab.withHelp("p.help.consoleButtons");
      this.addToolItems(tab, "consoleToolItem", "p.r.console.toolItems", "p.r.console.toolItem");
      tab.finish();
   }

   private void addToolItems(PreferenceTab tab, String preference, String countKey, String labelKey) {
      tab.addNumber(preference + "s", countKey, 0, 9);
      String label = SResources.getString(labelKey).replaceFirst("\\s*:\\s*$", "");

      for (int i = 1; i < 10; i++) {
         tab.addText(preference + i, label + " " + i, null);
      }
   }

   private void createStatisticsTab(PreferenceTab tab) {
      tab.addNumber("graphUpdateDelay", "p.r.graphs.updateDelay", 0, 600);
      tab.addNumber("statsDelay", "p.r.graphs.statsDelay", 1, 600);
      tab.addInfo("p.delayInfo");
      tab.finish();
   }

   private void createServersTab(PreferenceTab tab) {
      tab.addText("serverMetURL", "p.r.servers.serverMetURL");
      tab.finish();
   }

   private void createRoomsTab(PreferenceTab tab) {
      tab.addCheck("autoCloseRooms", "p.r.rooms.autoClose");
      tab.addCheck("autoOpenRooms", "p.r.rooms.autoOpen");
      tab.finish();
   }

   private void createWebBrowserTab(PreferenceSections sections) {
      // Windows and macOS always open the web pages with the browser of the system.
      if (SWT.getPlatform().equals("gtk")) {
         PreferenceTab program = sections.addSection("p.r.general.defaultBrowser");
         program.addInfo("p.webBrowserInfo");
         program.withHelp("p.help.webBrowser").addProgram("defaultWebBrowser", "hm.program");
         program.finish();
      }

      PreferenceTab favorites = sections.addSection("l.favorites");
      favorites.withHelp("p.help.bookmarks").addFile("bookmarksFile", "p.r.webbrowser.bookmarksFile", "*.html", "*.htm");
      favorites.withHelp("p.help.adr").addFile("adrFile", "p.r.webbrowser.adrFile", "*.adr");
      favorites.addNumber("maxFavoriteLength", "p.r.webbrowser.maxFavoriteLength", 0, 500);
      favorites.finish();
      PreferenceTab buttons = sections.addSection("l.toolItems");
      this.addToolItems(buttons, "webBrowserToolItem", "p.r.webbrowser.toolItems", "p.r.webbrowser.toolItem");
      buttons.finish();
   }

   private static String[] getLocales() {
      // Translations now ship on the classpath (inside the jar), so list those; also
      // include any sancho_<locale>.properties the user dropped in the home dir as an
      // override. (Previously this scanned only the home dir, so the list came up empty
      // once the bundled files moved into the jar.)
      TreeSet<String> locales = new TreeSet<>();

      try {
         CodeSource codeSource = RootPreferencePage.class.getProtectionDomain().getCodeSource();
         if (codeSource != null && codeSource.getLocation() != null) {
            File classpathRoot = new File(codeSource.getLocation().toURI());
            if (classpathRoot.isFile()) {
               ZipFile jar = new ZipFile(classpathRoot);

               try {
                  Enumeration<? extends ZipEntry> entries = jar.entries();

                  while (entries.hasMoreElements()) {
                     addLocale(locales, entries.nextElement().getName());
                  }
               } finally {
                  jar.close();
               }
            } else if (classpathRoot.isDirectory()) {
               addLocalesFromDir(locales, classpathRoot);
            }
         }
      } catch (Exception e) {
         Sancho.pDebug("getLocales: " + e);
      }

      addLocalesFromDir(locales, new File(VersionInfo.getHomeDirectory()));
      return locales.toArray(new String[0]);
   }

   private static void addLocalesFromDir(Set<String> locales, File dir) {
      File[] files = dir.listFiles(new PropertiesFilter());
      if (files != null) {
         for (int i = 0; i < files.length; i++) {
            addLocale(locales, files[i].getName());
         }
      }
   }

   private static void addLocale(Set<String> locales, String fileName) {
      // Extract <locale> from a top-level "sancho_<locale>.properties"; skip the base
      // sancho.properties and any nested path such as sancho/version.properties.
      String prefix = VersionInfo.getName() + "_";
      String suffix = ".properties";
      if (fileName.indexOf(47) < 0 && fileName.indexOf(92) < 0 && fileName.startsWith(prefix) && fileName.endsWith(suffix)) {
         String locale = fileName.substring(prefix.length(), fileName.length() - suffix.length());
         if (locale.length() > 0) {
            locales.add(locale);
         }
      }
   }

   // Accepts sancho_*.properties translation files when enumerating available locales.
   static class PropertiesFilter implements FilenameFilter {
      public boolean accept(File dir, String name) {
         String lower = name.toLowerCase();
         return lower.startsWith(VersionInfo.getName()) && lower.endsWith(".properties");
      }
   }
}
