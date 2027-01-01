package sancho.view;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import org.eclipse.jface.preference.PreferenceConverter;
import org.eclipse.jface.preference.PreferenceStore;
import org.eclipse.swt.SWT;
import org.eclipse.swt.SWTError;
import org.eclipse.swt.SWTException;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.custom.StackLayout;
import org.eclipse.swt.dnd.Clipboard;
import org.eclipse.swt.dnd.TextTransfer;
import org.eclipse.swt.dnd.Transfer;
import org.eclipse.swt.events.DisposeEvent;
import org.eclipse.swt.events.DisposeListener;
import org.eclipse.swt.events.ShellEvent;
import org.eclipse.swt.events.ShellListener;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.core.CoreFactory;
import sancho.model.mldonkey.AccountCollection;
import sancho.model.mldonkey.DiskSpace;
import sancho.model.mldonkey.File;
import sancho.core.ICore;
import sancho.core.Notice;
import sancho.core.Sancho;
import sancho.model.mldonkey.utility.RefusedRequest;
import sancho.utility.MyObservable;
import sancho.utility.MyObserver;
import sancho.utility.SwissArmy;
import sancho.utility.VersionInfo;
import sancho.view.console.ConsoleBuffer;
import sancho.view.mainWindow.CToolBar;
import sancho.view.mainWindow.MenuBar;
import sancho.view.mainWindow.Minimizer;
import sancho.view.mainWindow.MinimizerTray;
import sancho.view.preferences.AssociationChecker;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.preferences.PreferencesDialog;
import sancho.view.status.NoticeHistory;
import sancho.view.utility.AbstractTab;
import sancho.view.utility.DNDBox;
import sancho.view.utility.DownloadCompleteDialog;
import sancho.view.utility.IDSelector;
import sancho.view.utility.LinkRipper;
import sancho.view.utility.SResources;
import sancho.view.utility.Splash;
import sancho.view.utility.VersionChecker;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.BugDialog;
import sancho.view.utility.dialogs.DialogIcon;

public class MainWindow implements ShellListener, MyObserver, DisposeListener {
   private static final int TRANSFER = 0;
   private static final int SEARCH = 1;
   private static final int SERVER = 2;
   private static final int SHARES = 3;
   private static final int CONSOLE = 4;
   private static final int STATISTICS = 5;
   private static final int MESSAGES = 6;
   private static final int ROOMS = 7;
   private static final int WEBBROWSER = 8;
   private static final int STATUS = 9;
   public static final String[] ALL_TAB_IDS = new String[]{
      "tab.transfers", "tab.search", "tab.servers", "tab.shares", "tab.console", "tab.statistics", "tab.friends", "tab.rooms", "tab.webbrowser",
      "tab.status"
   };
   private static final String prefString = "mainWindow";
   private String titleBarText = VersionInfo.getName() + " " + VersionInfo.getVersion();
   private CToolBar coolBar;
   private StatusLine statusLine;
   private StackLayout stackLayout;
   private Minimizer minimizer;
   private Shell shell;
   private Composite mainComposite;
   private Composite pageContainer;
   private List registeredTabs;
   private AbstractTab activeTab;
   private LinkRipper linkRipper = null;
   private static Clipboard clipboard;
   private DownloadCompleteDialog downloadCompleteDialog;
   private DNDBox dndBox;
   private boolean closing;
   // False until the constructor has finished building the tabs and opened the window.
   // The tray icon is created early (so a start-in-tray launch can hide to it before the
   // tabs exist), and the splash pumps the event loop while tabs are created, so without
   // this guard a tray double-click during startup restores a half-built, empty window.
   private volatile boolean guiReady;
   // The tabs that not everybody can use, with the permission that they need.
   private static final Map<Integer, Predicate<AccountCollection>> TAB_PERMISSIONS = Map.of(
      SHARES, AccountCollection::canUseShares, CONSOLE, AccountCollection::canUseConsole, STATUS, AccountCollection::canSeeStatus
   );
   private final Set<Integer> hiddenTabs = new HashSet<>();
   // For the tab and for the one of the status bar.
   private final ConsoleBuffer consoleBuffer = new ConsoleBuffer();
   private final NoticeHistory noticeHistory = new NoticeHistory();
   private boolean uploadsHidden;

   public MainWindow(Display display) {
      Sancho.bHasLoaded = true;
      if (Sancho.monitorMode) {
         Splash.dispose();
         this.shell = new Shell(display, 262152);
         this.shell.addDisposeListener(this);
         this.registeredTabs = new ArrayList();
         Sancho.getCoreFactory().addObserver(this);
         this.dndBox = new DNDBox(this);
      } else {
         clipboard = new Clipboard(display);
         this.shell = new Shell(display);
         this.shell.setImages(VersionInfo.getProgramIcons());
         this.shell.setLayout(new FillLayout());
         this.shell.addShellListener(this);
         boolean useTray = VersionInfo.hasTray()
            && display.getSystemTray() != null
            && PreferenceLoader.loadBoolean("systrayEnabled");
         this.minimizer = (Minimizer)(useTray ? new MinimizerTray(this, this.titleBarText) : new Minimizer(this, this.titleBarText));
         this.minimizer.setTitleBarText();
         Splash.updateText("splash.creatingGUI");
         this.registeredTabs = new ArrayList();
         this.createContents(this.shell);
         this.shell.addDisposeListener(this);
         Sancho.getCoreFactory().addObserver(this);
         Splash.dispose();
         this.restoreWindowBounds(this.shell);
         if (!VersionInfo.hasTray() || !PreferenceLoader.loadBoolean("windowStartTray") && !Sancho.startTray) {
            if (PreferenceLoader.loadBoolean("windowStartMinimized") || Sancho.startMinimized) {
               this.shell.setMinimized(true);
            }

            this.shell.open();
         } else if (!SWT.getPlatform().equals("gtk") && !SWT.getPlatform().equals("fox")) {
            this.minimizer.minimize(true);
         } else {
            this.shell.open();
            this.minimizer.minimize(true);
         }

         // Force a full recursive layout now that the shell has its restored bounds.
         // Otherwise mainComposite's GridLayout may not allocate the CToolBar row
         // until the first manual resize, leaving the navigation bar invisible at
         // startup (layoutCoolBar() alone only re-lays-out the inner composite).
         this.shell.layout(true, true);

         if (PreferenceLoader.loadBoolean("dndBox")) {
            this.toggleDNDBox();
         }

         display.addFilter(1, new Listener() {
            public void handleEvent(Event event) {
               if ((event.stateMask & SWT.MOD1) != 0 || (event.stateMask & 65536) != 0) {
                  if ((event.stateMask & 65536) != 0) {
                     if (event.keyCode == 16777219) {
                        int prevIndex = MainWindow.this.getCurrentTabIndex() - 1;
                        if (prevIndex < 0) {
                           prevIndex = MainWindow.this.getTabCount() - 1;
                        }

                        MainWindow.this.setCurrentTab(prevIndex);
                     } else if (event.keyCode == 16777220) {
                        int nextIndex = MainWindow.this.getCurrentTabIndex() + 1;
                        if (nextIndex >= MainWindow.this.getTabCount()) {
                           nextIndex = 0;
                        }

                        MainWindow.this.setCurrentTab(nextIndex);
                     }
                  }

                  if (event.keyCode >= 49 && event.keyCode <= 57) {
                     int tabNumber = event.keyCode - 48;
                     if (tabNumber <= MainWindow.this.getTabCount()) {
                        MainWindow.this.setCurrentTab(tabNumber - 1);
                     }
                  }

                  if ((event.stateMask & SWT.MOD1) != 0 && event.keyCode == 116) {
                     MainWindow.this.sendTorrentsFromHD();
                  }
               }
            }
         });
      }

      if (PreferenceLoader.loadBoolean("versionCheck")) {
         new VersionChecker(this.shell, this.statusLine, 4444, false);
      }

      // Windows only: if some file/URL associations are missing, offer to create them.
      AssociationChecker.checkAndPrompt(this.shell);

      // The window is fully built and opened now, so the tray icon may act on clicks.
      this.guiReady = true;
      if (this.coolBar != null) {
         this.updatePermissions();
      }

      // Now there is a window to tell if they fail.
      PreferenceLoader.startCopies(display);

      try {
         while (!this.shell.isDisposed()) {
            if (!display.readAndDispatch()) {
               display.sleep();
            }
         }
      } catch (SWTError swtError) {
         if (Sancho.debug) {
            swtError.printStackTrace();
            if (swtError.throwable != null) {
               swtError.throwable.printStackTrace();
            }
         } else {
            StringWriter writer = new StringWriter();
            if (this.activeTab != null) {
               writer.write(this.activeTab.toString() + "\n");
            }

            swtError.printStackTrace(new PrintWriter(writer, true));
            if (swtError.throwable != null) {
               swtError.throwable.printStackTrace(new PrintWriter(writer, true));
            }

            new BugDialog(new Shell(display), writer.toString()).open();
         }
      } catch (SWTException swtException) {
         if (Sancho.debug) {
            swtException.printStackTrace();
            if (swtException.throwable != null) {
               swtException.throwable.printStackTrace();
            }
         } else {
            StringWriter writer = new StringWriter();
            if (this.activeTab != null) {
               writer.write(this.activeTab.toString() + "\n");
            }

            swtException.printStackTrace(new PrintWriter(writer, true));
            if (swtException.throwable != null) {
               swtException.throwable.printStackTrace(new PrintWriter(writer, true));
            }

            new BugDialog(new Shell(display), writer.toString()).open();
         }
      } catch (Exception exception) {
         if (Sancho.debug) {
            exception.printStackTrace();
         } else {
            StringWriter writer = new StringWriter();
            if (this.activeTab != null) {
               writer.write(this.activeTab.toString() + "\n");
            }

            exception.printStackTrace(new PrintWriter(writer, true));
            new BugDialog(new Shell(display), writer.toString()).open();
         }
      }

      StringWriter writer = new StringWriter();
      new Throwable().printStackTrace(new PrintWriter(writer, true));
   }

   private int getCurrentTabIndex() {
      return this.registeredTabs.indexOf(this.activeTab);
   }

   private int getTabCount() {
      return this.registeredTabs.size();
   }

   private void setCurrentTab(int index) {
      AbstractTab tab = (AbstractTab)this.registeredTabs.get(index);
      tab.setActive();
   }

   private void createContents(Shell shell) {
      this.mainComposite = new Composite(shell, 0);
      this.mainComposite.setLayout(WidgetFactory.createGridLayout(1, 1, 1, 0, 1, false));
      new MenuBar(this);
      new Label(this.mainComposite, 258).setLayoutData(new GridData(768));
      this.coolBar = new CToolBar(this, PreferenceLoader.loadBoolean("toolbarSmallButtons"));
      String sashPrefName = "mainWindowSash";
      SashForm sashForm = WidgetFactory.createSashForm(this.mainComposite, sashPrefName);
      sashForm.setLayoutData(new GridData(1808));
      this.pageContainer = new Composite(sashForm, 0);
      this.stackLayout = new StackLayout();
      this.pageContainer.setLayout(this.stackLayout);
      Composite statusComposite = new Composite(sashForm, 0);
      statusComposite.setLayout(new FillLayout());
      WidgetFactory.loadSashForm(sashForm, sashPrefName);
      this.observeAccounts();
      this.addTabs();
      this.coolBar.layoutCoolBar();
      this.statusLine = new StatusLine(this, sashForm, this.pageContainer, statusComposite);
      this.updateStatusConsole();
   }

   private void addTab(int tabIndex) {
      if (tabIndex != 8 || !Sancho.noBrowser) {
         Splash.updateText("splash.creatingTab", SResources.getString(ALL_TAB_IDS[tabIndex]), tabIndex + 1);
         switch (tabIndex) {
            case 0:
               this.registeredTabs.add(new TransferTab(this, ALL_TAB_IDS[tabIndex]));
               break;
            case 1:
               this.registeredTabs.add(new SearchTab(this, ALL_TAB_IDS[tabIndex]));
               break;
            case 2:
               this.registeredTabs.add(new ServerTab(this, ALL_TAB_IDS[tabIndex]));
               break;
            case 3:
               this.registeredTabs.add(new SharesTab(this, ALL_TAB_IDS[tabIndex]));
               break;
            case 4:
               this.registeredTabs.add(new ConsoleTab(this, ALL_TAB_IDS[tabIndex]));
               break;
            case 5:
               this.registeredTabs.add(new StatisticTab(this, ALL_TAB_IDS[tabIndex]));
               break;
            case 6:
               this.registeredTabs.add(new FriendsTab(this, ALL_TAB_IDS[tabIndex]));
               break;
            case 7:
               this.registeredTabs.add(new RoomsTab(this, ALL_TAB_IDS[tabIndex]));
               break;
            case 8:
               // WebBrowserTab_win32 reimplemented OLE/COM event dispatch for the
               // 2008-era 32-bit SWT. Its COMObject callbacks (int method(int[]))
               // no longer match modern 64-bit SWT (long method(long[])), so it is
               // broken. The standard Browser widget handles win32 natively now, so
               // always use the portable WebBrowserTab.
               Object tab = new WebBrowserTab(this, ALL_TAB_IDS[tabIndex]);
               this.registeredTabs.add(tab);
               break;
            case 9:
               this.registeredTabs.add(new StatusTab(this, ALL_TAB_IDS[tabIndex]));
         }
      }
   }

   public void switchToFriends() {
      for (int i = 0; i < this.registeredTabs.size(); i++) {
         AbstractTab tab = (AbstractTab)this.registeredTabs.get(i);
         if (tab instanceof FriendsTab) {
            this.setCurrentTab(i);
            break;
         }
      }
   }

   // Opens the history of the notices, if the Status tab is there.
   public void switchToNotices() {
      for (int i = 0; i < this.registeredTabs.size(); i++) {
         AbstractTab tab = (AbstractTab)this.registeredTabs.get(i);
         if (tab instanceof StatusTab) {
            this.setCurrentTab(i);
            ((StatusTab)tab).showNotices();
            break;
         }
      }
   }

   public void autoSearch(String text) {
      for (int i = 0; i < this.registeredTabs.size(); i++) {
         AbstractTab tab = (AbstractTab)this.registeredTabs.get(i);
         if (tab instanceof SearchTab) {
            ((SearchTab)tab).autoSearch(text);
            this.setCurrentTab(i);
            break;
         }
      }
   }

   private void addTabs() {
      this.updateHiddenTabs();
      this.getVisibleTabs().forEach(this::addTab);
      this.updateUploads();
      this.setVisible(true);
      AbstractTab tab = (AbstractTab)this.registeredTabs.get(0);
      tab.setActive();
   }

   private void observeAccounts() {
      if (Sancho.hasCollectionFactory()) {
         this.getCore().getAccountCollection().addObserver(this);
      }
   }

   // The core sends nothing for what the user is not allowed to see, so it would always be empty. Cores that do
   // not say what the user can do keep it, and until the answer of a new connection arrives nothing changes.
   private boolean isForbidden(Predicate<AccountCollection> permission, boolean current) {
      if (!Sancho.hasCollectionFactory()) {
         return current;
      } else if (!AccountCollection.isSupported(this.getCore())) {
         return false;
      } else {
         AccountCollection accounts = this.getCore().getAccountCollection();
         return accounts.isLoaded() ? !permission.test(accounts) : current;
      }
   }

   private void updatePermissions() {
      this.updateTabs();
      this.updateUploads();
      this.updateStatusConsole();
   }

   private void updateUploads() {
      this.uploadsHidden = this.isForbidden(AccountCollection::canSeeUploads, this.uploadsHidden);

      for (Object tab : this.registeredTabs) {
         if (tab instanceof TransferTab) {
            ((TransferTab)tab).setUploadsHidden(this.uploadsHidden);
         }
      }
   }

   public NoticeHistory getNoticeHistory() {
      return this.noticeHistory;
   }

   public ConsoleBuffer getConsoleBuffer() {
      return this.consoleBuffer;
   }

   private void updateStatusConsole() {
      if (this.statusLine != null) {
         this.statusLine.setConsoleHidden(this.hiddenTabs.contains(CONSOLE));
      }
   }

   private void updateHiddenTabs() {
      TAB_PERMISSIONS.forEach((tabIndex, permission) -> {
         if (this.isForbidden(permission, this.hiddenTabs.contains(tabIndex))) {
            this.hiddenTabs.add(tabIndex);
         } else {
            this.hiddenTabs.remove(tabIndex);
         }
      });
   }

   // The tabs that the user has chosen, in their order, without the hidden ones. There is always one.
   private List<Integer> getVisibleTabs() {
      List<Integer> visibleTabs = new ArrayList<>();

      for (char id : IDSelector.loadIDs("mainWindowTabs", this.getAllTabIDs()).toCharArray()) {
         int tabIndex = id - 'A';
         if (!this.hiddenTabs.contains(tabIndex) && (tabIndex != WEBBROWSER || !Sancho.noBrowser)) {
            visibleTabs.add(tabIndex);
         }
      }

      if (visibleTabs.isEmpty()) {
         visibleTabs.add(TRANSFER);
      }

      return visibleTabs;
   }

   private void updateTabs() {
      Set<Integer> hiddenBefore = new HashSet<>(this.hiddenTabs);
      this.updateHiddenTabs();
      if (!this.hiddenTabs.equals(hiddenBefore)) {
         List<Integer> visibleTabs = this.getVisibleTabs();

         // First the new ones, so that there is always a tab.
         for (int position = 0; position < visibleTabs.size(); position++) {
            if (this.findTab(visibleTabs.get(position)) == null) {
               this.insertTab(visibleTabs.get(position), position);
            }
         }

         for (int tabIndex = 0; tabIndex < ALL_TAB_IDS.length; tabIndex++) {
            AbstractTab tab = this.findTab(tabIndex);
            if (tab != null && !visibleTabs.contains(tabIndex)) {
               this.removeTab(tab);
            }
         }

         this.coolBar.layoutCoolBar();
      }
   }

   private AbstractTab findTab(int tabIndex) {
      for (Object tab : this.registeredTabs) {
         if (((AbstractTab)tab).getName().equals(ALL_TAB_IDS[tabIndex])) {
            return (AbstractTab)tab;
         }
      }

      return null;
   }

   private void removeTab(AbstractTab tab) {
      this.registeredTabs.remove(tab);
      if (tab.isActive()) {
         this.setCurrentTab(0);
      }

      this.coolBar.removeMainToolButton(tab.getToolButton());
      tab.dispose();
   }

   private void insertTab(int tabIndex, int position) {
      this.addTab(tabIndex);
      AbstractTab tab = (AbstractTab)this.registeredTabs.remove(this.registeredTabs.size() - 1);
      this.registeredTabs.add(position, tab);
      this.coolBar.moveLastMainToolButton(position);
      tab.setVisible(this.shell.isVisible() && !this.shell.getMinimized());
   }

   public AbstractTab getActiveTab() {
      return this.activeTab;
   }

   public LinkRipper openLinkRipper() {
      this.linkRipper = new LinkRipper(new Shell(), this);
      this.linkRipper.create();
      return this.linkRipper;
   }

   public LinkRipper getLinkRipper() {
      return this.linkRipper;
   }

   public void closeLinkRipper() {
      this.linkRipper = null;
   }

   private void removeAllTabs() {
      for (int i = 0; i < this.registeredTabs.size(); i++) {
         AbstractTab tab = (AbstractTab)this.registeredTabs.get(i);
         tab.setInActive();
         tab.dispose();
      }

      this.registeredTabs.clear();
      ((StackLayout)this.pageContainer.getLayout()).topControl = null;
      this.pageContainer.layout();
      this.activeTab = null;
   }

   public void resetTabs() {
      this.removeAllTabs();
      this.getCoolBar().reset();
      this.addTabs();
      this.getCoolBar().layoutCoolBar();
      System.gc();
   }

   public void setActive(AbstractTab tab) {
      // The View menu can choose the tab that is already open.
      if (this.activeTab != null && this.activeTab != tab) {
         this.activeTab.setInActive();
      }

      this.stackLayout.topControl = tab.getContent();
      this.pageContainer.layout();
      this.activeTab = tab;
   }

   public void openPreferences() {
      PreferencesDialog dialog = new PreferencesDialog(this.shell);
      dialog.open();
      if (dialog.wasSaved()) {
         Iterator iterator = this.registeredTabs.iterator();

         while (iterator.hasNext()) {
            ((AbstractTab)iterator.next()).updateDisplay();
         }

         if (this.getCore() != null) {
            this.getCore().updatePreferences();
         }

         this.statusLine.updateDisplay();
      }
   }

   public void restoreWindowBounds(Shell shell) {
      if (PreferenceLoader.loadBoolean("windowMaximized")) {
         shell.setMaximized(true);
      } else {
         shell.setBounds(PreferenceLoader.loadRectangle("windowBounds"));
      }

      int alpha = PreferenceLoader.loadInt("windowAlpha");
      if (alpha >= 10 && alpha <= 255) {
         shell.setAlpha(alpha);
      }
   }

   public void saveWindowBounds(Shell shell) {
      PreferenceStore preferenceStore = PreferenceLoader.getPreferenceStore();
      if (shell.getMaximized()) {
         preferenceStore.setValue("windowMaximized", shell.getMaximized());
      } else {
         PreferenceConverter.setValue(preferenceStore, "windowBounds", shell.getBounds());
         preferenceStore.setValue("windowMaximized", shell.getMaximized());
      }

      preferenceStore.setValue("windowAlpha", shell.getAlpha());
   }

   public void update(MyObservable observable, final Object arg, int eventType) {
      if (this.shell != null && !this.shell.isDisposed() && !this.closing) {
         if (observable instanceof AccountCollection && arg == observable) {
            this.shell.getDisplay().asyncExec(() -> {
               if (!this.shell.isDisposed() && this.guiReady && this.coolBar != null) {
                  this.updatePermissions();
               }
            });
         } else if (observable instanceof CoreFactory) {
            // asyncExec so this core-thread observer callback doesn't block on the
            // UI thread; the update is fire-and-forget and asyncExec keeps order.
            this.shell.getDisplay().asyncExec(new Runnable() {
               public void run() {
                  if (MainWindow.this.shell != null && !MainWindow.this.shell.isDisposed()) {
                     if (arg instanceof File) {
                        if (PreferenceLoader.loadBoolean("downloadCompleteDialog")) {
                           if (MainWindow.this.downloadCompleteDialog == null) {
                              MainWindow.this.downloadCompleteDialog = new DownloadCompleteDialog(new Shell(), MainWindow.this);
                              MainWindow.this.downloadCompleteDialog.open();
                           }

                           MainWindow.this.downloadCompleteDialog.addFile((File)arg);
                        }
                     } else if (arg instanceof Boolean) {
                        boolean connected = arg == Boolean.TRUE;
                        for (Object tabObject : MainWindow.this.registeredTabs) { AbstractTab tab = (AbstractTab)tabObject;
                           if (connected) {
                              tab.onConnect();
                           } else {
                              tab.onDisconnect();
                           }
                        }

                        if (connected && MainWindow.this.coolBar != null) {
                           MainWindow.this.observeAccounts();
                           MainWindow.this.updatePermissions();
                        }

                        if (MainWindow.this.statusLine != null) {
                           MainWindow.this.statusLine.setConnected(connected);
                        }

                        if (MainWindow.this.minimizer != null) {
                           MainWindow.this.minimizer.setConnected(connected);
                        }

                        if (MainWindow.this.dndBox != null) {
                           MainWindow.this.dndBox.setConnected(connected);
                        }
                     } else if (arg instanceof String && MainWindow.this.statusLine != null) {
                        MainWindow.this.statusLine.setText((String)arg);
                     } else if (arg instanceof RefusedRequest && MainWindow.this.statusLine != null && Sancho.hasCollectionFactory()) {
                        MainWindow.this.statusLine.showNotice(((RefusedRequest)arg).getNotice(Sancho.getCore()));
                     } else if (arg instanceof Notice && MainWindow.this.statusLine != null) {
                        MainWindow.this.statusLine.showNotice((Notice)arg);
                     } else if (arg instanceof DiskSpace && MainWindow.this.statusLine != null) {
                        MainWindow.this.statusLine.updateDiskSpace();
                        if (MainWindow.this.activeTab instanceof StatusTab) {
                           ((StatusTab)MainWindow.this.activeTab).refresh();
                        }
                     }
                  }
               }
            });
         }
      }
   }

   public void configureTabs() {
      IDSelector idSelector = new IDSelector(
         this.shell,
         this.getTabLegend(),
         this.getPreferenceString(),
         "Tabs",
         SResources.getString("l.tabs"),
         SResources.getString("dlg.tabs.heading"),
         DialogIcon.TAB
      );
      if (idSelector.open() == 0) {
         idSelector.savePrefs();
         this.resetTabs();
      }
   }

   public void toggleDNDBox() {
      if (this.dndBox == null) {
         this.dndBox = new DNDBox(this);
         PreferenceLoader.getPreferenceStore().setValue("dndBox", true);
      } else {
         this.dndBox.close();
         this.dndBox = null;
         PreferenceLoader.getPreferenceStore().setValue("dndBox", false);
      }
   }

   public void closeDownloadCompleteDialog() {
      this.downloadCompleteDialog = null;
   }

   public Composite getMainComposite() {
      return this.mainComposite;
   }

   public StatusLine getStatusline() {
      return this.statusLine;
   }

   public List getTabs() {
      return this.registeredTabs;
   }

   public String getPreferenceString() {
      return "mainWindow";
   }

   public String getAllTabIDs() {
      return IDSelector.createIDString(ALL_TAB_IDS);
   }

   public String[] getTabLegend() {
      return ALL_TAB_IDS;
   }

   public Composite getPageContainer() {
      return this.pageContainer;
   }

   public ICore getCore() {
      return Sancho.getCoreFactory().getCore();
   }

   public Shell getShell() {
      return this.shell;
   }

   public CToolBar getCoolBar() {
      return this.coolBar;
   }

   public Minimizer getMinimizer() {
      return this.minimizer;
   }

   // Whether startup has finished (tabs built, window opened). The tray icon ignores
   // clicks until then, so it cannot restore a half-constructed window during the splash.
   public boolean isGuiReady() {
      return this.guiReady;
   }

   public void setVisible(boolean visible) {
      for (int i = 0; i < this.registeredTabs.size(); i++) {
         ((AbstractTab)this.registeredTabs.get(i)).setVisible(visible);
      }
   }

   public void shellActivated(ShellEvent event) {
   }

   public void shellClosed(ShellEvent event) {
      event.doit = Sancho.isRestarting() || this.minimizer.close();
      this.setVisible(false);
   }

   public void shellDeactivated(ShellEvent event) {
   }

   public void shellDeiconified(ShellEvent event) {
      if (!this.minimizer.isRestoring()) {
         this.minimizer.restore();
      }

      this.setVisible(true);
   }

   public void shellIconified(ShellEvent event) {
      event.doit = this.minimizer.minimize();
      this.setVisible(false);
   }

   public void sendTorrentsFromHD() {
      if (Sancho.hasCollectionFactory()) {
         FileDialog fileDialog = new FileDialog(this.getShell(), 2);
         fileDialog.setFilterExtensions(new String[]{"*.torrent"});
         if (fileDialog.open() != null && Sancho.getCore() != null) {
            String path = fileDialog.getFilterPath() + System.getProperty("file.separator");
            String[] fileNames = fileDialog.getFileNames();

            for (int i = 0; i < fileNames.length; i++) {
               SwissArmy.sendLink(Sancho.getCore(), path + fileNames[i]);
            }

            this.statusLine.setText(SResources.getString("sl.linksSent") + fileNames.length);
         }
      }
   }

   public static void copyToClipboard(String text) {
      if (text != null && !text.equals("") && clipboard != null && !clipboard.isDisposed()) {
         clipboard.setContents(new String[]{text}, new Transfer[]{TextTransfer.getInstance()});
         if (SWT.getPlatform().equals("fox")) {
            Shell shell = new Shell();
            Text textWidget = new Text(shell, 2);
            textWidget.setText(text);
            textWidget.selectAll();
            textWidget.copy();
            textWidget.dispose();
            shell.dispose();
         }
      }
   }

   public void widgetDisposed(DisposeEvent event) {
      this.saveWindowBounds(this.shell);
      if (this.getLinkRipper() != null) {
         this.getLinkRipper().close();
      }

      if (this.downloadCompleteDialog != null) {
         this.downloadCompleteDialog.close();
      }

      if (this.dndBox != null) {
         this.dndBox.close();
      }

      Iterator iterator = this.registeredTabs.iterator();

      while (iterator.hasNext()) {
         ((AbstractTab)iterator.next()).dispose();
      }

      if (PreferenceLoader.loadBoolean("killSpawnedCoreOnExit") && (Sancho.getCoreConsole() != null || Sancho.spawnAborted && !Sancho.isRestarting())) {
         Sancho.send((short)3);
         if (Sancho.getCoreConsole() != null) {
            this.getStatusline().setText(SResources.getString("menu.file.killCore"));
            Sancho.killCoreConsole();
         }
      } else if (PreferenceLoader.loadBoolean("killCoreOnExit") && !Sancho.isRestarting() && Sancho.getCoreFactory().isConnected()) {
         Sancho.send((short)3);
      }

      if (Sancho.getCore() != null) {
         this.closing = true;
         Sancho.getCoreFactory().deleteObservers();
         Sancho.getCoreFactory().disconnect();
      }

      if (clipboard != null && !clipboard.isDisposed()) {
         clipboard.dispose();
      }
   }

}
