package sancho.view.utility.setupWizard;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import org.eclipse.swt.widgets.Text;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.FormDialog;

/** Base of the windows with the data to connect to a core. The ones of the SSH tunnel only show if it is used. */
public abstract class HostFormDialog extends FormDialog {
   private static final int MAX_PORT = 65535;
   private static final String LOCAL_HOST = "127.0.0.1";
   private HostObject shownHost;
   private boolean loading;
   private ScrolledComposite scrolledComposite;
   private Composite fields;
   private Text description;
   private Text hostname;
   private Spinner port;
   private Text username;
   private Text password;
   private Button askPassword;
   private Combo protocol;
   private Button useSsh;
   private int firstSshControl;
   private Text sshHost;
   private Spinner sshPort;
   private Text sshUser;
   private Text sshPassword;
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

   protected HostFormDialog(Shell shell, String title) {
      super(shell, title);
   }

   // With the tunnel, the fields may not fit in the screen.
   protected void createHostFields(Composite composite) {
      this.scrolledComposite = new ScrolledComposite(composite, SWT.V_SCROLL);
      this.scrolledComposite.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 2, 1));
      this.scrolledComposite.setExpandHorizontal(true);
      this.scrolledComposite.setExpandVertical(true);
      this.fields = new Composite(this.scrolledComposite, SWT.NONE);
      this.fields.setLayout(WidgetFactory.createGridLayout(2, 0, 0, 10, 8, false));
      this.scrolledComposite.setContent(this.fields);
      this.description = this.createText(this.fields, "hm.description", "", SWT.NONE);
      Composite row = this.createLabelledRow("hm.host", 3);
      this.hostname = this.createField(row, "", SWT.NONE);
      this.port = this.createPort(row, "hm.port");
      this.username = this.createText(this.fields, "hm.username", "", SWT.NONE);
      this.password = this.createText(this.fields, "hm.password", "", SWT.PASSWORD);
      this.askPassword = this.createCheck("hm.ask_pass");
      this.createLabel(this.fields, "hm.protocol");
      this.protocol = this.createCombo(this.fields, "mldonkey");
      this.protocol.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      createLine(this.fields, 2);
      this.useSsh = this.createCheck("hm.use_ssh");
      this.firstSshControl = this.fields.getChildren().length;
      this.createSshFields();
      this.alignLabels();
   }

   private void createSshFields() {
      Composite row = this.createLabelledRow("hm.ssh_host", 3);
      this.sshHost = this.createField(row, "", SWT.NONE);
      this.sshPort = this.createPort(row, "hm.port");
      this.sshUser = this.createText(this.fields, "hm.ssh_user", "", SWT.NONE);
      this.sshPassword = this.createText(this.fields, "hm.ssh_pass", "", SWT.PASSWORD);
      row = this.createLabelledRow("hm.ssh_rhost", 3);
      this.sshRemoteHost = this.createField(row, "", SWT.NONE);
      this.sshRemotePort = this.createPort(row, "hm.port");
      this.sshLocalPort = this.createPort(this.fields, "hm.ssh_lport");
      this.forwardPreview = this.createCheck("hm.ssh_fwd_p");
      row = this.createLabelledRow("hm.preview", 4);
      this.previewLocalPort = this.createPort(row, "hm.local");
      this.previewRemotePort = this.createPort(row, "hm.remote");
      row = this.createLabelledRow("hm.proxy", 2);
      this.proxyType = this.createCombo(row, SResources.getString("hm.noProxy"), "HTTP", "SOCKS5", "SOCKS4");
      this.proxy = this.createField(row, "", SWT.NONE);
      this.proxy.setMessage(SResources.getString("hm.proxyExample"));
      row = this.createLabelledRow("hm.ssh_proxy_user", 3);
      this.proxyUser = this.createField(row, "", SWT.NONE);
      this.proxyPassword = this.createText(row, "hm.password", "", SWT.PASSWORD);
   }

   // Also the labels of the hidden fields count, so that nothing moves when they show.
   private void alignLabels() {
      Label widest = null;
      int width = 0;

      for (Control control : this.fields.getChildren()) {
         if (control instanceof Label && (control.getStyle() & SWT.SEPARATOR) == 0) {
            int labelWidth = control.computeSize(SWT.DEFAULT, SWT.DEFAULT).x;
            width = Math.max(width, labelWidth);
            widest = widest == null ? (Label)control : widest;
         }
      }

      GridData gridData = new GridData();
      gridData.widthHint = width;
      widest.setLayoutData(gridData);
   }

   private Composite createLabelledRow(String labelKey, int columns) {
      this.createLabel(this.fields, labelKey);
      return this.createRow(this.fields, columns);
   }

   private Spinner createPort(Composite composite, String labelKey) {
      this.createLabel(composite, labelKey);
      return this.createSpinner(composite, 1, MAX_PORT, 1);
   }

   private Button createCheck(String labelKey) {
      Button button = new Button(this.fields, SWT.CHECK);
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
         this.hostChanged();
      }

      if (!this.loading) {
         super.changed();
      }
   }

   protected void hostChanged() {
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
      boolean preview = this.forwardPreview.getSelection();
      this.previewLocalPort.setEnabled(preview);
      this.previewRemotePort.setEnabled(preview);
      boolean hasProxy = this.proxyType.getSelectionIndex() > 0;
      this.proxy.setEnabled(hasProxy);
      this.proxyUser.setEnabled(hasProxy);
      this.proxyPassword.setEnabled(hasProxy);
      Control[] controls = this.fields.getChildren();
      boolean visible = this.useSsh.getSelection();
      if (this.scrolledComposite.getMinHeight() == 0 || controls[this.firstSshControl].getVisible() != visible) {
         for (int i = this.firstSshControl; i < controls.length; i++) {
            setShown(controls[i], visible);
         }

         this.fields.layout();
         this.scrolledComposite.setMinHeight(this.fields.computeSize(SWT.DEFAULT, SWT.DEFAULT).y);
         this.fitHeight();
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

   // The connection to the core goes into the tunnel by this computer.
   protected String getWarning() {
      HostObject host = this.shownHost;
      boolean local = host == null || host.hostname.equals(LOCAL_HOST) || host.hostname.equalsIgnoreCase("localhost");
      return host == null || !host.use_ssh || local && host.port == host.ssh_lport
         ? super.getWarning()
         : format("hm.warning.tunnel", LOCAL_HOST, String.valueOf(host.ssh_lport));
   }
}
