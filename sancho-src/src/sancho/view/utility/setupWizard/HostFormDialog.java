package sancho.view.utility.setupWizard;

import java.io.File;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import org.eclipse.swt.widgets.Text;
import sancho.core.ConnectionTest;
import sancho.utility.VersionInfo;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.FormDialog;
import sancho.view.utility.dialogs.InfoButton;
import sancho.view.utility.dialogs.TextDialog;
import sancho.view.utility.dialogs.UnderlineTabRenderer;

/** Base of the windows with the data to connect to a core, in a tab for the core and another one for the SSH tunnel. */
public abstract class HostFormDialog extends FormDialog {
   private static final int MAX_PORT = 65535;
   private static final int PAGE_WIDTH_IN_CHARS = 80;
   private HostObject shownHost;
   private boolean loading;
   private CTabFolder tabFolder;
   private CTabItem sshTab;
   private Composite sshPage;
   private Text description;
   private Text hostname;
   private Spinner port;
   private Text username;
   private Text password;
   private Button askPassword;
   private Combo protocol;
   private Button useSsh;
   private Text sshHost;
   private Spinner sshPort;
   private Text sshUser;
   private Text sshPassword;
   private Text sshKey;
   private Text sshRemoteHost;
   private Spinner sshRemotePort;
   private Spinner sshLocalPort;
   private Button forwardPreview;
   private Spinner previewLocalPort;
   private Spinner previewRemotePort;
   private Combo proxyType;
   private Text proxy;
   private Text proxyUser;
   private Text proxyPassword;
   private Button testConnectionButton;
   private Button testTunnelButton;
   private ConnectionTest connectionTest;

   protected HostFormDialog(Shell shell, String title) {
      super(shell, title);
   }

   // The tabs reach the borders of the window, so the content has no margins.
   protected void createHostFields(Composite composite) {
      this.tabFolder = UnderlineTabRenderer.createTabFolder(composite);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true, 2, 1);
      gridData.widthHint = this.convertWidthInCharsToPixels(PAGE_WIDTH_IN_CHARS);
      this.tabFolder.setLayoutData(gridData);
      Composite corePage = this.createPage();
      this.createCoreFields(corePage);
      this.sshPage = this.createPage();
      this.createSshFields(this.sshPage);
      alignLabels(corePage, this.sshPage);
      this.tabFolder.getItem(0).setText(escape(SResources.getString("hm.tab.core")));
      this.sshTab = this.tabFolder.getItem(1);
      this.sshTab.setText(escape(SResources.getString("hm.tab.tunnel")));
      this.tabFolder.setSelection(0);
   }

   private Composite createPage() {
      Composite page = new Composite(this.tabFolder, SWT.NONE);
      page.setLayout(WidgetFactory.createGridLayout(2, MARGIN, 14, 10, 8, false));
      new CTabItem(this.tabFolder, SWT.NONE).setControl(page);
      return page;
   }

   protected void createMessage(Composite composite) {
      Composite area = new Composite(composite, SWT.NONE);
      area.setLayout(WidgetFactory.createGridLayout(2, MARGIN, 0, 0, 0, false));
      ((GridLayout)area.getLayout()).marginBottom = 10;
      area.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, false, 2, 1));
      super.createMessage(area);
   }

   private void createCoreFields(Composite page) {
      this.description = this.createText(page, "hm.description", "", SWT.NONE);
      Composite row = this.createLabelledRow(page, "hm.host", 3);
      this.hostname = this.createField(row, "", SWT.NONE);
      this.port = this.createPort(row, "hm.port");
      this.username = this.createText(page, "hm.username", "", SWT.NONE);
      this.password = this.createText(page, "hm.password", "", SWT.PASSWORD);
      this.askPassword = this.createCheck(page, "hm.ask_pass");
      this.createLabel(page, "hm.protocol");
      this.protocol = this.createCombo(page, "mldonkey");
      this.protocol.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
   }

   private void createSshFields(Composite page) {
      this.useSsh = this.createCheck(page, "hm.use_ssh");
      Composite row = this.createLabelledRow(page, "hm.ssh_host", 3);
      this.sshHost = this.createField(row, "", SWT.NONE);
      this.sshPort = this.createPort(row, "hm.port");
      row = this.createLabelledRow(page, "hm.ssh_user", 3);
      this.sshUser = this.createField(row, "", SWT.NONE);
      this.sshPassword = this.createText(row, "hm.password", "", SWT.PASSWORD);
      this.sshKey = this.createPathText(page, "hm.ssh_key", "", this::chooseKey);
      this.sshKey.setMessage(SResources.getString("hm.usualKeys"));
      row = this.sshKey.getParent();
      ((GridLayout)row.getLayout()).numColumns++;
      new InfoButton(row, format("hm.ssh_key.help", VersionInfo.getSSHDirectory()));
      row = this.createLabelledRow(page, "hm.ssh_rhost", 3);
      this.sshRemoteHost = this.createField(row, "", SWT.NONE);
      this.sshRemotePort = this.createPort(row, "hm.port");
      this.sshLocalPort = this.createPort(page, "hm.ssh_lport");
      this.forwardPreview = this.createCheck(page, "hm.ssh_fwd_p");
      row = this.createLabelledRow(page, "hm.preview", 4);
      this.previewLocalPort = this.createPort(row, "hm.local");
      this.previewRemotePort = this.createPort(row, "hm.remote");
      row = this.createLabelledRow(page, "hm.proxy", 2);
      this.proxyType = this.createCombo(row, SResources.getString("hm.noProxy"), "HTTP", "SOCKS5", "SOCKS4");
      this.proxy = this.createField(row, "", SWT.NONE);
      this.proxy.setMessage(SResources.getString("hm.proxyExample"));
      row = this.createLabelledRow(page, "hm.ssh_proxy_user", 3);
      this.proxyUser = this.createField(row, "", SWT.NONE);
      this.proxyPassword = this.createText(row, "hm.password", "", SWT.PASSWORD);
   }

   private String chooseKey() {
      FileDialog dialog = new FileDialog(this.getShell(), SWT.OPEN);
      dialog.setFilterPath(VersionInfo.getSSHDirectory());
      return dialog.open();
   }

   // The same width in all the pages, so that the fields do not move from one tab to the other.
   private static void alignLabels(Composite... pages) {
      int width = 0;

      for (Composite page : pages) {
         for (Control control : page.getChildren()) {
            width = control instanceof Label ? Math.max(width, control.computeSize(SWT.DEFAULT, SWT.DEFAULT).x) : width;
         }
      }

      for (Composite page : pages) {
         for (Control control : page.getChildren()) {
            if (control instanceof Label) {
               GridData gridData = new GridData();
               gridData.widthHint = width;
               control.setLayoutData(gridData);
            }
         }
      }
   }

   private Composite createLabelledRow(Composite page, String labelKey, int columns) {
      this.createLabel(page, labelKey);
      return this.createRow(page, columns);
   }

   private Spinner createPort(Composite composite, String labelKey) {
      this.createLabel(composite, labelKey);
      return this.createSpinner(composite, 1, MAX_PORT, 1);
   }

   private Button createCheck(Composite page, String labelKey) {
      Button button = new Button(page, SWT.CHECK);
      button.setText(SResources.getString(labelKey));
      button.setLayoutData(new GridData(SWT.BEGINNING, SWT.CENTER, false, false, 2, 1));
      button.addListener(SWT.Selection, event -> this.changed());
      return button;
   }

   private Combo createCombo(Composite composite, String... items) {
      Combo combo = new Combo(composite, SWT.READ_ONLY);
      combo.setItems(items);
      combo.addListener(SWT.Selection, event -> this.changed());
      return combo;
   }

   protected HostObject getShownHost() {
      return this.shownHost;
   }

   protected void focusHostname() {
      this.tabFolder.setSelection(0);
      this.hostname.setFocus();
      this.hostname.selectAll();
   }

   // What is written from now on goes to this host.
   protected void showHost(HostObject host) {
      this.shownHost = host;
      this.loading = true;
      this.description.setText(host.description);
      this.hostname.setText(host.hostname);
      this.port.setSelection(host.port);
      this.username.setText(host.username);
      this.password.setText(host.password);
      this.askPassword.setSelection(host.ask_pass);
      this.protocol.select(0);
      this.useSsh.setSelection(host.use_ssh);
      this.sshHost.setText(host.ssh_host);
      this.sshPort.setSelection(host.ssh_port);
      this.sshUser.setText(host.ssh_user);
      this.sshPassword.setText(host.ssh_pass);
      this.sshKey.setText(host.ssh_key);
      this.sshRemoteHost.setText(host.ssh_rhost);
      this.sshRemotePort.setSelection(host.ssh_rport);
      this.sshLocalPort.setSelection(host.ssh_lport);
      this.forwardPreview.setSelection(host.ssh_fwd_p);
      this.previewLocalPort.setSelection(host.ssh_plport);
      this.previewRemotePort.setSelection(host.ssh_prport);
      String[] proxies = {"", host.ssh_http_proxy, host.ssh_socks5_proxy, host.ssh_socks4_proxy};
      int type = 0;

      for (int i = proxies.length - 1; i > 0; i--) {
         type = proxies[i].isEmpty() ? type : i;
      }

      this.proxyType.select(type);
      this.proxy.setText(proxies[type]);
      this.proxyUser.setText(host.ssh_proxy_user);
      this.proxyPassword.setText(host.ssh_proxy_pass);
      this.loading = false;
      this.changed();
   }

   protected void changed() {
      if (this.shownHost != null && !this.loading) {
         this.readFields(this.shownHost);
         this.updateSshFields();
         this.endTest();
         this.hostChanged();
      }

      if (!this.loading) {
         super.changed();
      }
   }

   protected void hostChanged() {
   }

   protected void createButtonBarStart(Composite row) {
      this.testConnectionButton = this.createStartButton(row, "hm.testConnection", () -> this.test(false));
      this.testTunnelButton = this.createStartButton(row, "hm.testTunnel", () -> this.test(true));
   }

   // Hidden buttons keep their place, so that the window is always wide enough for them.
   protected void setTestButtonsShown(boolean shown) {
      this.testConnectionButton.setVisible(shown);
      this.testTunnelButton.setVisible(shown);
   }

   // The result is only for the data that was tried, so any change removes it.
   private void endTest() {
      if (this.connectionTest != null) {
         this.connectionTest.cancel();
         this.connectionTest = null;
      }

      this.updateTestButtons();
   }

   private void updateTestButtons() {
      boolean ready = this.connectionTest == null && validateHost(this.shownHost) == null;
      this.testConnectionButton.setEnabled(ready);
      this.testTunnelButton.setEnabled(ready && this.shownHost.use_ssh);
   }

   private void test(boolean onlyTunnel) {
      HostObject host = this.shownHost.copy();
      if (!onlyTunnel && host.ask_pass) {
         String heading = format("dlg.password.heading", host.hostname);
         String subheading = format("dlg.password.header", host.username, String.valueOf(host.port));
         host.password = new TextDialog(this.getShell(), DialogIcon.KEY, heading, subheading, "hm.password", "", "b.logIn").asSecret().ask();
         if (host.password == null) {
            return;
         }
      }

      this.connectionTest = new ConnectionTest(host, onlyTunnel);
      this.updateTestButtons();
      this.showMessage(SResources.getString("hm.testing"));
      this.connectionTest.start(this.getShell(), this::showResult);
   }

   private void showResult(boolean successful, String text) {
      this.connectionTest = null;
      this.updateTestButtons();
      String warning = this.getWarning();
      String message = text.contains(warning) ? text : text + "\n" + warning;
      // Logging in is not enough if it does not go through the tunnel.
      if (successful && warning.isEmpty()) {
         this.showSuccess(message);
      } else {
         this.showProblem(message);
      }
   }

   public boolean close() {
      if (this.connectionTest != null) {
         this.connectionTest.cancel();
         this.connectionTest = null;
      }

      return super.close();
   }

   private void readFields(HostObject host) {
      host.description = this.description.getText().trim();
      host.hostname = this.hostname.getText().trim();
      host.port = this.port.getSelection();
      host.username = this.username.getText();
      host.password = this.password.getText();
      host.ask_pass = this.askPassword.getSelection();
      host.coreProtocol = this.protocol.getSelectionIndex();
      host.use_ssh = this.useSsh.getSelection();
      host.ssh_host = this.sshHost.getText().trim();
      host.ssh_port = this.sshPort.getSelection();
      host.ssh_user = this.sshUser.getText();
      host.ssh_pass = this.sshPassword.getText();
      host.ssh_key = this.sshKey.getText().trim();
      host.ssh_rhost = this.sshRemoteHost.getText().trim();
      host.ssh_rport = this.sshRemotePort.getSelection();
      host.ssh_lport = this.sshLocalPort.getSelection();
      host.ssh_fwd_p = this.forwardPreview.getSelection();
      host.ssh_plport = this.previewLocalPort.getSelection();
      host.ssh_prport = this.previewRemotePort.getSelection();
      int type = this.proxyType.getSelectionIndex();
      String address = this.proxy.getText().trim();
      host.ssh_http_proxy = type == 1 ? address : "";
      host.ssh_socks5_proxy = type == 2 ? address : "";
      host.ssh_socks4_proxy = type == 3 ? address : "";
      host.ssh_proxy_user = this.proxyUser.getText();
      host.ssh_proxy_pass = this.proxyPassword.getText();
   }

   private void updateSshFields() {
      boolean tunnel = this.useSsh.getSelection();
      setFieldsEnabled(this.sshPage, tunnel);
      this.useSsh.setEnabled(true);
      boolean preview = tunnel && this.forwardPreview.getSelection();
      this.previewLocalPort.setEnabled(preview);
      this.previewRemotePort.setEnabled(preview);
      boolean hasProxy = tunnel && this.proxyType.getSelectionIndex() > 0;
      this.proxy.setEnabled(hasProxy);
      this.proxyUser.setEnabled(hasProxy);
      this.proxyPassword.setEnabled(hasProxy);
      String title = escape(SResources.getString(tunnel ? "hm.tab.tunnelOn" : "hm.tab.tunnel"));
      if (!this.sshTab.getText().equals(title)) {
         this.sshTab.setText(title);
      }
   }

   private static void setFieldsEnabled(Composite composite, boolean enabled) {
      for (Control control : composite.getChildren()) {
         if (control.getClass() == Composite.class) {
            setFieldsEnabled((Composite)control, enabled);
         } else if (!(control instanceof Label)) {
            control.setEnabled(enabled);
         }
      }
   }

   protected static void setShown(Control control, boolean shown) {
      GridData gridData = control.getLayoutData() == null ? new GridData() : (GridData)control.getLayoutData();
      gridData.exclude = !shown;
      control.setLayoutData(gridData);
      control.setVisible(shown);
   }

   // The text of the problem, or null.
   protected static String validateHost(HostObject host) {
      if (host.hostname.isEmpty()) {
         return SResources.getString("hm.problem.host");
      } else if (!host.use_ssh) {
         return null;
      } else if (host.ssh_host.isEmpty() || host.ssh_user.isEmpty() || host.ssh_rhost.isEmpty()) {
         return SResources.getString("hm.problem.ssh");
      } else {
         String address = host.ssh_http_proxy + host.ssh_socks5_proxy + host.ssh_socks4_proxy;
         return address.isEmpty() || isHostAndPort(address) ? null : SResources.getString("hm.problem.proxy");
      }
   }

   private static boolean isHostAndPort(String address) {
      if (!address.matches("[^\\s:]+:\\d{1,5}")) {
         return false;
      }

      int number = Integer.parseInt(address.substring(address.indexOf(':') + 1));
      return number > 0 && number <= MAX_PORT;
   }

   protected String getWarning() {
      HostObject host = this.shownHost;
      if (host == null || !host.use_ssh) {
         return super.getWarning();
      } else if (!host.ssh_key.isEmpty() && !new File(host.ssh_key).isFile()) {
         return SResources.getString("hm.warning.key");
      } else {
         return host.entersTunnel() ? super.getWarning() : format("hm.warning.tunnel", HostObject.LOCAL_HOST, String.valueOf(host.ssh_lport));
      }
   }
}
