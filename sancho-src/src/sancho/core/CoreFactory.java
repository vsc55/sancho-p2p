package sancho.core;

import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.function.Supplier;
import org.eclipse.swt.widgets.Display;
import sancho.model.mldonkey.Option;
import sancho.model.mldonkey.utility.RefusedRequest;
import sancho.utility.MyObservable;
import sancho.utility.MyObserver;
import sancho.utility.SwissArmy;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;
import sancho.view.utility.dialogs.TextDialog;
import sancho.view.utility.Splash;
import sancho.view.utility.SResources;
import sancho.view.utility.setupWizard.ConnectionProblemDialog;
import sancho.view.utility.setupWizard.ConnectionsDialog;
import sancho.view.utility.setupWizard.SetupWizardDialog;

public class CoreFactory extends MyObservable implements MyObserver, Runnable {
   public static final int CLOSE = 1;
   public static final int OK = 0;
   public static final int RETRY = 2;
   private boolean automated;
   protected boolean autoReconnecting;
   private long connectedAt;
   private int hostIndex;
   private long loginLockedUntil;
   protected String sResult;
   private boolean brc;
   private int irc;
   private int connectRC;
   private ICore core;
   protected Display display;
   private boolean hasConnected;
   private String hostname;
   private int numRetries;
   private String password;
   private boolean ask_pass;
   protected int port;
   private Socket socket;
   private String username;
   private boolean wantToConnect;
   private String description;

   public CoreFactory(Display display) {
      this.display = display;
      this.connectRC = -1;
      this.automated = false;
   }

   public int connect() {
      int result;
      while ((result = this.startCore()) == 2) {
         this.numRetries++;
         this.updateSplash("splash.connecting");
         int delay = PreferenceLoader.loadInt("autoReconnectDelay");
         long lockSeconds = this.getLoginLockSeconds();
         if (lockSeconds > 0L) {
            delay = (int)Math.min((long)delay, lockSeconds);
         }

         while (this.autoReconnecting && delay > 0) {
            this.notifyObject(this.getReconnectStatus(delay--));
            SwissArmy.threadSleep(1000);
         }

         if (!this.autoReconnecting) {
            this.setChanged();
            this.notifyObservers("");
         }
      }

      return result;
   }

   public void disconnect() {
      if (this.core != null) {
         this.core.disconnect();
         if (this.core instanceof MLDonkeyCore) {
            ((MLDonkeyCore)this.core).deleteObservers();
         }

         this.setDisconnected();
      }
   }

   // Shows why there is no connection. The result is the one of startCore(): 2 to try again and 1 to leave it.
   protected int askAfterProblem(Supplier<ConnectionProblemDialog> problem) {
      while (true) {
         int answer = this.askProblem(problem);
         if (answer == ConnectionProblemDialog.OK) {
            return 2;
         }

         if (isLeaving(answer)) {
            return 1;
         }

         if (this.changeConnection()) {
            return 2;
         }
      }
   }

   private static boolean isLeaving(int answer) {
      return answer != ConnectionProblemDialog.OK && answer != ConnectionProblemDialog.OTHER;
   }

   private int askProblem(Supplier<ConnectionProblemDialog> problem) {
      int[] answer = new int[]{ConnectionProblemDialog.CANCEL};
      this.display.syncExec(() -> {
         Splash.setVisible(false);
         answer[0] = problem.get().open();
         if (answer[0] == ConnectionProblemDialog.OK) {
            Splash.setVisible(true);
         }
      });
      return answer[0];
   }

   // False if the user did not choose one, and then nothing changes.
   private boolean changeConnection() {
      if (!this.setupWizard()) {
         return false;
      }

      // The core that Sancho started, if any, is not the one of the new connection.
      if (Sancho.getCoreConsole() != null) {
         this.display.syncExec(() -> Sancho.getCoreConsole().getShell().close());
      }

      Sancho.killCoreConsole();
      return true;
   }

   // A problem before the core answers. When Sancho was only started to send links, it does not ask.
   protected int onUnreachable(String headingKey, String address, String text) {
      return this.automated
         ? (this.changeConnection() ? 2 : 1)
         : this.askAfterProblem(() -> new ConnectionProblemDialog(DialogIcon.CROSS, SResources.getString(headingKey), address, text));
   }

   protected synchronized int getConnectRC() {
      return this.connectRC;
   }

   public String getDescription() {
      if (this.core == null) {
         return "";
      } else if (this.description != null && !this.description.equals("")) {
         return this.description;
      } else {
         return this.hostname != null ? this.hostname : "";
      }
   }

   public ICore getCore() {
      return this.core;
   }

   // The number of the saved connection.
   public int getHostIndex() {
      return this.hostIndex;
   }

   public String getHostname() {
      return this.hostname;
   }

   public String getHTTPPort() {
      String value = "";
      Option httpPort = (Option)this.core.getOptionCollection().get("http_port");
      if (httpPort != null) {
         value = httpPort.getValue();
      }

      return value;
   }

   // Where the web server of the core answers.
   public String getHTTPAddress() {
      return this.hostname + ":" + this.getHTTPPort();
   }

   public int getPort() {
      return this.port;
   }

   public int getNumRetries() {
      return this.numRetries;
   }

   public String getPassword() {
      return this.password;
   }

   public Socket getSocket() {
      return this.socket;
   }

   public String getUptime() {
      return SwissArmy.calcUptime(this.connectedAt);
   }

   public String getUsername() {
      return this.username;
   }

   public void initialize() {
      this.readPreferences(0, false);
      Thread thread = new Thread(this);
      thread.setDaemon(true);
      thread.start();
   }

   protected Socket openSocket() throws IOException {
      return new Socket(this.hostname, this.port);
   }

   public int initializeSocket() {
      this.updateSplash("splash.initializeSocket", "", 0);

      try {
         if (this.socket != null && !this.socket.isClosed()) {
            this.socket.close();
         }

         this.socket = this.openSocket();
         return 0;
      } catch (UnknownHostException unknownHost) {
         return this.autoReconnecting
            ? 2
            : this.onUnreachable("dlg.noHost.heading", this.hostname, "");
      } catch (IOException ioError) {
         if (Sancho.getCoreConsole() != null) {
            this.display.syncExec(new Runnable() {
               public void run() {
                  Sancho.getCoreConsole().getShell().open();
               }
            });
         }

         return this.autoReconnecting
            ? 2
            : this.onUnreachable(
               "dlg.noCore.heading", HeaderDialog.format("dlg.noCore.info", this.hostname + ":" + this.port), SResources.getString("dlg.noCore.text")
            );
      }
   }

   public int interactiveConnect() {
      if (!this.checkIfInitialized()) {
         return 1;
      } else if (PreferenceLoader.loadBoolean("hostManagerOnStart") && !this.setupWizard()) {
         return 1;
      } else {
         this.automated = false;
         this.wantToConnect = true;
         return this.successfulConnect();
      }
   }

   public boolean isAutoReconnecting() {
      return this.autoReconnecting;
   }

   public boolean isConnected() {
      return this.core != null ? this.core.isConnected() : false;
   }

   public void notifyObject(Object message) {
      this.setChanged();
      this.notifyObservers(message);
   }

   protected int onConnectionDenied() {
      return this.askAfterProblem(
         () -> new ConnectionProblemDialog(
            DialogIcon.CROSS, SResources.getString("dlg.denied.heading"), this.hostname + ":" + this.port, SResources.getString("dlg.denied.text")
         )
      );
   }

   private long getLoginLockSeconds() {
      return Math.max(0L, (this.loginLockedUntil - System.currentTimeMillis() + 999L) / 1000L);
   }

   private String getLoginLockText(String key) {
      return SResources.getString(key).replace("{0}", SwissArmy.calcTimeOfSeconds(this.getLoginLockSeconds()));
   }

   // A single countdown: while the login is locked only the lock time matters, not the retry delay.
   private String getReconnectStatus(int delay) {
      return this.getLoginLockSeconds() > 0L ? this.getLoginLockText("l.loginLocked") : "[" + delay + "] " + SResources.getString("l.waitingToReconnect");
   }

   private int onLoginLocked() {
      return this.askAfterProblem(() -> ConnectionProblemDialog.forLock(this::getLoginLockSeconds));
   }

   private int onInvalidPassword() {
      while (true) {
         int answer = this.askProblem(
            () -> new ConnectionProblemDialog(
               DialogIcon.KEY, SResources.getString("dlg.badLogin.heading"), HeaderDialog.format("dlg.badLogin.info", this.username, this.hostname), ""
            )
         );
         if (isLeaving(answer)) {
            return 1;
         }

         if (answer == ConnectionProblemDialog.OTHER) {
            if (this.changeConnection()) {
               return 2;
            }

            continue;
         }

         // The same password would fail again. With "ask for the password", startCore() asks for it.
         if (this.ask_pass) {
            return 2;
         }

         String entered = this.askForPassword();
         if (entered != null) {
            this.password = entered;
            return 2;
         }
      }
   }

   private String askForPassword() {
      String entered = this.askForPassword(
         HeaderDialog.format("dlg.password.heading", this.hostname), HeaderDialog.format("dlg.password.header", this.username, String.valueOf(this.port))
      );
      this.sResult = null;
      return entered;
   }

   public void readPreferences(int hostIndex) {
      this.readPreferences(hostIndex, true);
   }

   public boolean checkIfInitialized() {
      if (!PreferenceLoader.loadBoolean("initialized")) {
         if (!this.setupWizard()) {
            return false;
         }

         PreferenceLoader.getPreferenceStore().setValue("initialized", true);
         PreferenceLoader.saveStore();
         Sancho.spawnCore();
      }

      return true;
   }

   public void readPreferences(int hostIndex, boolean reload) {
      if (reload && !Sancho.automated && PreferenceLoader.loadBoolean("useLastFile")) {
         SwissArmy.writeLastFile(hostIndex);
      }

      if (!PreferenceLoader.contains("hm_" + hostIndex + "_hostname")) {
         hostIndex = 0;
      }

      this.hostIndex = hostIndex;
      this.port = this.port != 0 && !reload ? this.port : PreferenceLoader.loadInt("hm_" + hostIndex + "_port");
      this.hostname = this.hostname != null && !reload ? this.hostname : PreferenceLoader.loadString("hm_" + hostIndex + "_hostname");
      this.username = this.username != null && !reload ? this.username : PreferenceLoader.loadString("hm_" + hostIndex + "_username");
      this.password = this.password != null && !reload ? this.password : PreferenceLoader.loadString("hm_" + hostIndex + "_password");
      this.description = this.description != null && !reload ? this.description : PreferenceLoader.loadString("hm_" + hostIndex + "_description");
      this.ask_pass = this.ask_pass && !reload ? this.ask_pass : PreferenceLoader.loadBoolean("hm_" + hostIndex + "_ask_pass");
   }

   public synchronized void reconnect() {
      this.wantToConnect = true;
   }

   public void reconnect(int hostIndex) {
      this.readPreferences(hostIndex);
      this.reconnect();
   }

   public void reconnectO() {
      this.connect();
   }

   public void run() {
      while (true) {
         if (this.core == null && this.wantToConnect) {
            this.connectRC = this.connect();
            if (this.connectRC == 1) {
               this.wantToConnect = false;
            }
         }

         SwissArmy.threadSleep(1000);
      }
   }

   public synchronized void setAutomated(boolean automated) {
      this.automated = automated;
   }

   public synchronized void setAutoReconnect() {
      this.wantToConnect = true;
      this.autoReconnecting = true;
   }

   public void setAutoReconnecting(boolean autoReconnecting) {
      this.autoReconnecting = autoReconnecting;
   }

   public void setDisconnected() {
      synchronized (this) {
         this.wantToConnect = false;
         this.core = null;
      }

      this.setChanged();
      this.notifyObservers(Boolean.FALSE);
      this.setChanged();
      this.notifyObservers("");
   }

   public void setHostPort(String hostname, int port) {
      this.hostname = hostname;
      this.port = port;
   }

   public void setPassword(String password) {
      this.password = password;
   }

   // The connected user changed their own name or password (null: not changed). The connection goes on,
   // but the next one needs the new values, so they also go to the saved hosts that used the old ones.
   public void changeLogin(final String newUsername, final String newPassword) {
      final String oldUsername = this.username;
      final String oldPassword = this.password;
      if (newUsername != null) {
         this.username = newUsername;
      }

      if (newPassword != null) {
         this.password = newPassword;
      }

      this.display.asyncExec(new Runnable() {
         public void run() {
            CoreFactory.this.changeSavedLogins(oldUsername, oldPassword);
         }
      });
   }

   private void changeSavedLogins(String oldUsername, String oldPassword) {
      for (int index = 0; PreferenceLoader.contains("hm_" + index + "_hostname"); index++) {
         String prefix = "hm_" + index + "_";
         if (PreferenceLoader.loadString(prefix + "hostname").equals(this.hostname)
            && PreferenceLoader.loadInt(prefix + "port") == this.port
            && PreferenceLoader.loadString(prefix + "username").equalsIgnoreCase(oldUsername)) {
            PreferenceLoader.getPreferenceStore().setValue(prefix + "username", this.username);
            // A password that was never saved, because it is asked for each time, stays that way.
            if (!PreferenceLoader.loadBoolean(prefix + "ask_pass") && PreferenceLoader.loadString(prefix + "password").equals(oldPassword)) {
               PreferenceLoader.getPreferenceStore().setValue(prefix + "password", this.password);
            }
         }
      }

      PreferenceLoader.saveStore();
   }

   private boolean setupWizard() {
      this.brc = false;
      this.irc = 0;
      this.display.syncExec(new Runnable() {
         public void run() {
            Splash.setVisible(false);
            if (PreferenceLoader.loadBoolean("initialized")) {
               ConnectionsDialog dialog = new ConnectionsDialog(null, CoreFactory.this.hostIndex, false);
               CoreFactory.this.brc = dialog.open() == ConnectionsDialog.OK;
               CoreFactory.this.irc = CoreFactory.this.brc ? dialog.getSelectedIndex() : 0;
            } else {
               CoreFactory.this.brc = new SetupWizardDialog(null).open() == SetupWizardDialog.OK;
            }

            Splash.setVisible(true);
         }
      });
      if (this.brc) {
         this.readPreferences(this.irc);
      }

      return this.brc;
   }

   public void setUsername(String username) {
      this.username = username;
   }

   public synchronized void setWantToConnect(boolean wantToConnect) {
      this.wantToConnect = wantToConnect;
   }

   public String getStatusString() {
      return SResources.getString("e.state.connected") + this.getConnectedString() + this.getCoreVersion();
   }

   public int startCore() {
      this.loginLockedUntil = 0L;
      int socketResult = this.initializeSocket();
      if (socketResult != 2 && socketResult != 1) {
         if (this.core != null) {
            this.core.deleteObservers();
         }

         if (this.ask_pass) {
            String entered = this.askForPassword();
            if (entered != null) {
               this.password = entered;
            }
         }

         this.core = (ICore)(Sancho.monitorMode
            ? new MLDonkeyCoreMonitor(this.socket, this.username, this.password, this.automated)
            : new MLDonkeyCore(this.socket, this.username, this.password, this.automated));
         this.core.addObserver(this);
         this.core.connect();
         Thread coreThread = new Thread(this.core);
         coreThread.setDaemon(true);
         coreThread.start();
         int timeout = PreferenceLoader.loadInt("connectionTimeout");
         int attempts = timeout * 4;

         while (attempts-- > 0 && this.core != null && !this.core.semaphore()) {
            SwissArmy.threadSleep(250);
         }

         if (this.core != null && !this.core.isConnectionDenied()) {
            if (this.core.isInvalidPassword()) {
               int lockSeconds = this.core.getLoginLockSeconds();
               if (lockSeconds > 0) {
                  this.loginLockedUntil = System.currentTimeMillis() + (long)lockSeconds * 1000L;
               }

               this.core.deleteObservers();
               this.core = null;
               if (this.autoReconnecting) {
                  return 2;
               }

               return lockSeconds > 0 ? this.onLoginLocked() : this.onInvalidPassword();
            } else {
               this.connectedAt = System.currentTimeMillis();
               this.autoReconnecting = false;
               this.hasConnected = true;
               this.setChanged();
               this.notifyObservers(this.getStatusString());
               this.setChanged();
               this.notifyObservers(Boolean.TRUE);
               return 0;
            }
         } else {
            if (this.core != null) {
               this.core.deleteObservers();
            }

            this.core = null;
            return this.autoReconnecting ? 2 : this.onConnectionDenied();
         }
      } else {
         return socketResult;
      }
   }

   public String getCoreVersion() {
      if (this.core != null) {
         String version = this.core.getCoreVersion();
         if (version.equals("")) {
            return version;
         } else {
            version = version + " | " + this.core.getProtocol();
            return " | " + version;
         }
      } else {
         return "";
      }
   }

   public String getConnectedString() {
      return "";
   }

   public int successfulConnect() {
      while (true) {
         int rc = this.getConnectRC();
         if (!this.display.readAndDispatch()) {
            SwissArmy.threadSleep(100);
            if (rc == 0 || rc == 1) {
               return rc;
            }
         }
      }
   }

   public void update(MyObservable observable, Object arg, int flag) {
      if (arg instanceof IOException && observable == this.core) {
         this.setDisconnected();
         if (this.hasConnected && PreferenceLoader.loadBoolean("autoReconnect")) {
            this.setAutoReconnect();
         }
      } else if (arg instanceof RefusedRequest && observable == this.core) {
         this.notifyObject(arg);
      }
   }

   public void updateSplash(final String text) {
      this.display.syncExec(new Runnable() {
         public void run() {
            Splash.updateText(text);
         }
      });
   }

   public void updateSplash(final String text, final String percent, final int index) {
      this.display.syncExec(new Runnable() {
         public void run() {
            Splash.updateText(text, percent, index);
         }
      });
   }

   // Null if the window is cancelled.
   public String askForPassword(final String heading, final String subheading) {
      this.display.syncExec(new Runnable() {
         public void run() {
            Splash.setVisible(false);
            CoreFactory.this.sResult = new TextDialog(null, DialogIcon.KEY, heading, subheading, "hm.password", "", "b.logIn").asSecret().ask();
            Splash.setVisible(true);
         }
      });
      return this.sResult;
   }
}
