package sancho.view.mainWindow;

import java.io.File;
import java.util.List;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.MenuAdapter;
import org.eclipse.swt.events.MenuEvent;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.ImageLoader;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.MenuItem;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import sancho.core.Sancho;
import sancho.model.mldonkey.AccountCollection;
import sancho.utility.SwissArmy;
import sancho.utility.VersionInfo;
import sancho.view.MainWindow;
import sancho.view.accounts.AccountsDialog;
import sancho.view.downloadComplete.DownloadCompleteShell;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.AbstractTab;
import sancho.view.utility.SResources;
import sancho.view.utility.VersionChecker;
import sancho.view.utility.WebLauncher;
import sancho.view.utility.dialogs.AboutDialog;
import sancho.view.utility.dialogs.ConfirmDialog;
import sancho.view.utility.dialogs.CoreVerbosityDialog;
import sancho.view.utility.dialogs.DebugDialog;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.dialogs.NoticeDialog;
import sancho.view.utility.dialogs.TextDialog;
import sancho.view.utility.setupWizard.ConnectionsDialog;

public class MenuBar implements Runnable {
   private MainWindow mainWindow;
   private Shell shell;
   private Menu mainMenuBar;
   private Menu subMenu;
   private MenuItem menuItem;
   private MenuItem accountsItem;
   private boolean fullScreen;

   public MenuBar(MainWindow mainWindow) {
      this.mainWindow = mainWindow;
      this.shell = mainWindow.getShell();
      this.createContent();
   }

   // Runnable target for the screenshot menu: grabs the window (or the whole screen when
   // fullScreen is set) and saves it as a PNG. Deferred via Display.timerExec so the menu
   // is gone before the grab.
   public void run() {
      int width = 0;
      int height = 0;
      int x = 0;
      int y = 0;
      Display display = this.shell.getDisplay();
      if (this.fullScreen) {
         Rectangle bounds = display.getBounds();
         width = bounds.width;
         height = bounds.height;
      } else {
         Rectangle bounds = this.shell.getBounds();
         width = bounds.width;
         height = bounds.height;
         x = bounds.x;
         y = bounds.y;
      }

      Image image = new Image(display, width, height);

      try {
         GC gc = new GC(display);
         gc.copyArea(image, x, y);
         gc.dispose();
         FileDialog fileDialog = new FileDialog(this.shell, 8192);
         fileDialog.setFilterExtensions(new String[]{"*.png"});
         String path = fileDialog.open();
         if (path != null) {
            ImageLoader loader = new ImageLoader();
            loader.data = new ImageData[]{image.getImageData()};
            loader.save(path, 5);
         }
      } catch (Exception exception) {
         // Don't let a failed save (e.g. a non-writable target path) disappear silently.
         NoticeDialog.openProblem(this.shell, SResources.getString("dlg.notSaved.heading"), "", exception.getMessage());
      } finally {
         // The window-sized Image was never disposed (neither on save nor on
         // cancel), leaking a large native bitmap on every screenshot.
         image.dispose();
      }
   }

   private void createContent() {
      this.mainMenuBar = new Menu(this.shell, 2);
      this.shell.setMenuBar(this.mainMenuBar);

      // --- File menu (rebuilt on show, so its items track the connection state) ---
      this.menuItem = new MenuItem(this.mainMenuBar, 64);
      this.menuItem.setText("&" + SResources.getString("menu.file"));
      final Menu fileMenu = new Menu(this.shell, 4);
      this.menuItem.setMenu(fileMenu);
      fileMenu.addMenuListener(new MenuAdapter() {
         public void menuShown(MenuEvent menuEvent) {
            MenuItem[] items = fileMenu.getItems();

            for (int i = 0; i < items.length; i++) {
               items[i].dispose();
            }

            if (Sancho.getCoreFactory().isAutoReconnecting()) {
               MenuBar.this.createMenuItem(fileMenu, "&" + SResources.getString("menu.file.stopAutoReconnect"), "nuke", new Listener() {
                  public void handleEvent(Event event) {
                     Sancho.getCoreFactory().setAutoReconnecting(false);
                  }
               });
            }

            if (Sancho.getCoreFactory().isConnected()) {
               MenuBar.this.createMenuItem(fileMenu, "&" + SResources.getString("menu.file.inputLink"), "tab.transfers.buttonSmall", new Listener() {
                  public void handleEvent(Event event) {
                     String link = new TextDialog(
                           MenuBar.this.mainWindow.getShell(),
                           DialogIcon.LINK,
                           SResources.getString("menu.file.inputLink"),
                           SResources.getString("dlg.link.header"),
                           "dlg.link",
                           "",
                           "b.download"
                        )
                        .ask();
                     if (link != null && Sancho.getCore() != null) {
                        SwissArmy.sendLink(Sancho.getCore(), link);
                     }
                  }
               });
               MenuBar.this.createMenuItem(
                  fileMenu, "&" + SResources.getString("menu.file.loadTorrents") + "\tCTRL+T", "tab.transfers.buttonSmall", new Listener() {
                     public void handleEvent(Event event) {
                        MenuBar.this.mainWindow.sendTorrentsFromHD();
                     }
                  }
               );
            }

            if (Sancho.getCoreFactory().isConnected() && Sancho.getCoreConsole() == null) {
               MenuBar.this.createMenuItem(fileMenu, "&" + SResources.getString("menu.file.killCore"), "nuke", new Listener() {
                  public void handleEvent(Event event) {
                     ConfirmDialog dialog = new ConfirmDialog(
                        MenuBar.this.shell,
                        DialogIcon.POWER,
                        SResources.getString("dlg.killCore.question"),
                        Sancho.getCoreFactory().getDescription(),
                        "menu.file.killCore"
                     );
                     if (dialog.withText(SResources.getString("dlg.killCore.text")).ask() && MenuBar.this.mainWindow.getCore() != null) {
                        Sancho.send((short)3);
                     }
                  }
               });
            }

            if (Sancho.hasCollectionFactory()) {
               MenuBar.this.createMenuItem(fileMenu, "&" + SResources.getString("menu.file.disconnect"), "menu-disconnect", new Listener() {
                  public void handleEvent(Event event) {
                     if (Sancho.getCore() != null) {
                        Sancho.getCoreFactory().disconnect();
                     }
                  }
               });
            } else {
               MenuBar.this.menuItem = new MenuItem(fileMenu, 64);
               MenuBar.this.menuItem.setText(SResources.getString("menu.file.connect"));
               MenuBar.this.menuItem.setImage(SResources.getImage("menu-connect"));
               Menu connectMenu = new Menu(MenuBar.this.menuItem);
               MenuBar.this.menuItem.setMenu(connectMenu);
               MenuBar.this.createMenuItem(connectMenu, "&" + SResources.getString("menu.file.reconnect"), "menu-connect", new Listener() {
                  public void handleEvent(Event event) {
                     Sancho.getCoreFactory().reconnect();
                  }
               });
               MenuBar.this.menuItem = new MenuItem(connectMenu, 2);

               for (int hostIndex = 0; hostIndex <= 0 || PreferenceLoader.contains("hm_" + hostIndex + "_hostname"); hostIndex++) {
                  final int host = hostIndex;
                  String prefix = host == 0 ? SResources.getString("l.default") + ": " : "";
                  String description = PreferenceLoader.loadString("hm_" + host + "_description");
                  if (description.equals("")) {
                     description = PreferenceLoader.loadString("hm_" + host + "_hostname") + ":" + PreferenceLoader.loadString("hm_" + host + "_port");
                  }

                  MenuBar.this.createMenuItem(connectMenu, prefix + description, "menu-connect", new Listener() {
                     public void handleEvent(Event event) {
                        Sancho.getCoreFactory().reconnect(host);
                     }
                  });
               }
            }

            MenuBar.this.menuItem = new MenuItem(fileMenu, 2);
            String exitText = SResources.getString("menu.file.exit");
            if (PreferenceLoader.loadBoolean("killCoreOnExit") && Sancho.getCoreFactory().isConnected()) {
               exitText = SResources.getString("menu.file.exitAndKill");
            }

            MenuBar.this.createMenuItem(fileMenu, exitText, "x", new Listener() {
               public void handleEvent(Event event) {
                  MenuBar.this.mainWindow.getMinimizer().forceClose();
                  MenuBar.this.shell.close();
               }
            });
         }
      });

      // --- View menu (one entry per tab, rebuilt on show) ---
      this.menuItem = new MenuItem(this.mainMenuBar, 64);
      this.menuItem.setText("&" + SResources.getString("menu.view"));
      final Menu viewMenu = new Menu(this.shell, 4);
      this.menuItem.setMenu(viewMenu);
      viewMenu.addMenuListener(new MenuAdapter() {
         public void menuShown(MenuEvent menuEvent) {
            MenuItem[] items = viewMenu.getItems();

            for (int i = 0; i < items.length; i++) {
               items[i].dispose();
            }

            List tabs = MenuBar.this.mainWindow.getTabs();

            for (int i = 0; i < tabs.size(); i++) {
               final AbstractTab tab = (AbstractTab)tabs.get(i);
               MenuBar.this.menuItem = new MenuItem(viewMenu, 8);
               MenuBar.this.menuItem.setText(tab.getToolButton().getText());
               MenuBar.this.menuItem.setImage(tab.getToolButton().getSmallInActiveImage());
               MenuBar.this.menuItem.addListener(13, new Listener() {
                  public void handleEvent(Event event) {
                     tab.setActive();
                  }
               });
            }

            MenuBar.this.menuItem = new MenuItem(viewMenu, 2);
            MenuBar.this.createMenuItem(viewMenu, "&" + SResources.getString("menu.view.tabSelector"), "preferences", new Listener() {
               public void handleEvent(Event event) {
                  MenuBar.this.mainWindow.configureTabs();
               }
            });
         }
      });

      // --- Tools menu ---
      this.menuItem = new MenuItem(this.mainMenuBar, 64);
      this.menuItem.setText("&" + SResources.getString("menu.tools"));
      this.subMenu = new Menu(this.shell, 4);
      this.menuItem.setMenu(this.subMenu);
      this.createMenuItem(this.subMenu, "&" + SResources.getString("menu.tools.downloadHistory"), "tab.transfers.buttonSmall", new Listener() {
         public void handleEvent(Event event) {
            File logFile = new File(VersionInfo.getDownloadLogFile());
            if (!logFile.exists()) {
               NoticeDialog.open(
                  MenuBar.this.shell, DialogIcon.CLOCK, SResources.getString("dlg.noHistory.heading"), SResources.getString("dlg.noHistory.info"), ""
               );
            } else {
               new DownloadCompleteShell(MenuBar.this.mainWindow.getShell()).open();
            }
         }
      });
      this.createMenuItem(this.subMenu, "&" + SResources.getString("menu.tools.debug"), "info", new Listener() {
         public void handleEvent(Event event) {
            new DebugDialog(MenuBar.this.shell).open();
         }
      });
      this.createMenuItem(this.subMenu, "&" + SResources.getString("menu.tools.coreVerbosity"), "info", new Listener() {
         public void handleEvent(Event event) {
            if (Sancho.hasCollectionFactory()) {
               new CoreVerbosityDialog(MenuBar.this.shell).open();
            }
         }
      });
      this.menuItem = new MenuItem(this.subMenu, 64);
      this.menuItem.setText(SResources.getString("menu.tools.transparency"));
      this.menuItem.setImage(SResources.getImage("transparency"));
      Menu transparencyMenu = new Menu(this.menuItem);
      this.menuItem.setMenu(transparencyMenu);

      for (int step = 0; step < 10; step++) {
         final int transparencyStep = step;
         this.createMenuItem(transparencyMenu, step * 10 + "%", null, new Listener() {
            public void handleEvent(Event event) {
               int alpha = 255 - 255 * transparencyStep * 10 / 100;
               MenuBar.this.shell.setAlpha(alpha);
            }
         });
      }

      this.createMenuItem(transparencyMenu, "Custom", null, new Listener() {
         public void handleEvent(Event event) {
            new AlphaInputDialog(MenuBar.this.shell).open();
         }
      });
      this.menuItem = new MenuItem(this.subMenu, 64);
      this.menuItem.setText(SResources.getString("menu.tools.screenshot"));
      this.menuItem.setImage(SResources.getImage("camera"));
      Menu screenshotMenu = new Menu(this.menuItem);
      this.menuItem.setMenu(screenshotMenu);
      this.createMenuItem(screenshotMenu, "&" + SResources.getString("menu.tools.screenshot.window"), "camera", new Listener() {
         public void handleEvent(Event event) {
            MenuBar.this.fullScreen = false;
            MenuBar.this.shell.getDisplay().timerExec(250, MenuBar.this);
         }
      });
      this.createMenuItem(screenshotMenu, "&" + SResources.getString("menu.tools.screenshot.screen"), "camera", new Listener() {
         public void handleEvent(Event event) {
            MenuBar.this.fullScreen = true;
            MenuBar.this.shell.getDisplay().timerExec(250, MenuBar.this);
         }
      });
      this.menuItem = new MenuItem(this.subMenu, 2);
      final Menu toolsMenu = this.subMenu;
      final int accountsIndex = toolsMenu.getItemCount();
      toolsMenu.addMenuListener(new MenuAdapter() {
         public void menuShown(MenuEvent event) {
            MenuBar.this.updateAccountsItem(toolsMenu, accountsIndex);
         }
      });
      this.createMenuItem(this.subMenu, "&" + SResources.getString("menu.tools.hostManager"), "cabinet", new Listener() {
         public void handleEvent(Event event) {
            ConnectionsDialog dialog = new ConnectionsDialog(MenuBar.this.mainWindow.getShell(), Sancho.getCoreFactory().getHostIndex(), true);
            if (dialog.open() == ConnectionsDialog.OK) {
               Sancho.getCoreFactory().disconnect();
               Sancho.getCoreFactory().reconnect(dialog.getSelectedIndex());
            }
         }
      });
      this.createMenuItem(this.subMenu, "&" + SResources.getString("menu.tools.preferences"), "preferences", new Listener() {
         public void handleEvent(Event event) {
            MenuBar.this.mainWindow.openPreferences();
         }
      });

      // --- Help menu ---
      this.menuItem = new MenuItem(this.mainMenuBar, 64);
      this.menuItem.setText("&" + SResources.getString("menu.help"));
      this.subMenu = new Menu(this.shell, 4);
      this.menuItem.setMenu(this.subMenu);
      this.createMenuItem(this.subMenu, "&" + SResources.getString("menu.help.homepage"), "earth", new URLListener(VersionInfo.getHomePage()));
      this.createMenuItem(this.subMenu, "&" + SResources.getString("menu.help.feedback"), "earth", new URLListener(VersionInfo.getBugPage()));
      this.menuItem = new MenuItem(this.subMenu, 2);
      this.createMenuItem(this.subMenu, "&" + SResources.getString("menu.help.checkVersion"), "ProgramIcon", new Listener() {
         public void handleEvent(Event event) {
            new VersionChecker(MenuBar.this.shell, MenuBar.this.mainWindow.getStatusline(), 0, true);
         }
      });
      this.createMenuItem(this.subMenu, "&" + SResources.getString("menu.help.about"), "commit_question", new Listener() {
         public void handleEvent(Event event) {
            new AboutDialog(MenuBar.this.shell).open();
         }
      });
   }

   // Users who cannot manage the others get an item for their own data. There is none without a connection, or with
   // an older core, which can only do it with console commands that show the passwords.
   private void updateAccountsItem(Menu menu, int index) {
      if (this.accountsItem != null) {
         this.accountsItem.dispose();
         this.accountsItem = null;
      }

      if (hasAccounts()) {
         boolean manager = Sancho.getCore().getAccountCollection().isManager();
         this.accountsItem = new MenuItem(menu, SWT.PUSH, index);
         this.accountsItem.setText("&" + SResources.getString(manager ? "menu.tools.accounts" : "menu.tools.profile"));
         this.accountsItem.setImage(SResources.getImage(manager ? "group" : "user"));
         this.accountsItem.addListener(SWT.Selection, event -> {
            if (hasAccounts()) {
               AccountsDialog.openFor(this.shell, Sancho.getCore().getAccountCollection());
            }
         });
      }
   }

   private static boolean hasAccounts() {
      return Sancho.hasCollectionFactory()
         && AccountCollection.isSupported(Sancho.getCore())
         && Sancho.getCore().getAccountCollection().isLoaded();
   }

   public MenuItem createMenuItem(Menu menu, String text, String imageName, Listener listener) {
      this.menuItem = new MenuItem(menu, 8);
      this.menuItem.setText(text);
      if (imageName != null) {
         this.menuItem.setImage(SResources.getImage(imageName));
      }

      this.menuItem.addListener(13, listener);
      return this.menuItem;
   }

   // The "Custom" transparency dialog: a 0..255 alpha slider that updates the main shell
   // live as it moves.
   private static class AlphaInputDialog extends HeaderDialog {
      private static final int MAX_ALPHA = 255;
      private final Shell mainShell;

      public AlphaInputDialog(Shell shell) {
         super(shell, SResources.getString("menu.tools.transparency"));
         this.mainShell = shell;
      }

      protected void createButtonsForButtonBar(Composite parent) {
         this.createButton(parent, IDialogConstants.OK_ID, SResources.getString("b.close"), true);
      }

      protected Control createDialogArea(Composite parent) {
         Composite area = (Composite)super.createDialogArea(parent);
         Spinner[] spinner = new Spinner[1];
         spinner[0] = this.createScale(
            area, 0, MAX_ALPHA, 0, MAX_ALPHA, this.mainShell.getAlpha() & 0xFF, () -> this.mainShell.setAlpha(spinner[0].getSelection())
         );
         return area;
      }
   }

   // A menu item that opens a URL (homepage / feedback) in the web browser.
   private static class URLListener implements Listener {
      private String url;

      public URLListener(String url) {
         this.url = url;
      }

      public void handleEvent(Event event) {
         WebLauncher.openLink(this.url);
      }
   }
}
