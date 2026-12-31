package sancho.view.preferences;

import java.util.Map;
import java.util.TreeMap;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import sancho.utility.TrustedSites;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.TextDialog;

/** The https sites whose certificate is accepted although it is not valid. */
public class CertificatesPreferencePage extends CPreferencePage {
   private static final int WIDTH = 420;
   private Map<String, String> sites = new TreeMap<>();
   private Table table;
   private Button removeButton;

   protected CertificatesPreferencePage(String title) {
      super(title);
   }

   protected Control createContents(Composite parent) {
      Composite composite = new Composite(parent, SWT.NONE);
      composite.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 10, false));
      this.createText(composite, "p.certificates.info");
      this.setupBooleanEditor("httpsTrustAll", "p.certificates.trustAll", new Composite(composite, SWT.NONE));
      this.createText(composite, "p.certificates.trustAllInfo");
      new Label(composite, SWT.NONE).setText(SResources.getString("p.certificates.sites"));
      this.table = new Table(composite, SWT.BORDER | SWT.MULTI | SWT.FULL_SELECTION | SWT.V_SCROLL | SWT.H_SCROLL);
      this.table.setHeaderVisible(true);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.widthHint = WIDTH;
      gridData.heightHint = 8 * this.table.getItemHeight();
      this.table.setLayoutData(gridData);
      this.createColumn("p.certificates.site", 170);
      this.createColumn("dlg.certificate", 540);
      this.table.addListener(SWT.Selection, event -> this.updateButtons());
      Composite row = new Composite(composite, SWT.NONE);
      row.setLayout(WidgetFactory.createGridLayout(2, 0, 0, 5, 0, true));
      this.createButton(row, "p.certificates.add", this::addSite);
      this.removeButton = this.createButton(row, "b.remove", this::removeSites);
      this.sites = TrustedSites.load();
      this.showSites();
      return composite;
   }

   private void createText(Composite composite, String key) {
      Label label = new Label(composite, SWT.WRAP);
      label.setText(SResources.getString(key));
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.widthHint = WIDTH;
      label.setLayoutData(gridData);
   }

   private void createColumn(String key, int width) {
      TableColumn column = new TableColumn(this.table, SWT.NONE);
      column.setText(SResources.getString(key));
      column.setWidth(width);
   }

   private Button createButton(Composite row, String key, Runnable action) {
      Button button = new Button(row, SWT.PUSH);
      button.setText(SResources.getString(key));
      button.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      button.addListener(SWT.Selection, event -> action.run());
      return button;
   }

   private void showSites() {
      this.table.removeAll();
      this.sites.forEach((site, fingerprint) -> {
         boolean any = fingerprint.equals(TrustedSites.ANY_CERTIFICATE);
         new TableItem(this.table, SWT.NONE).setText(new String[]{site, any ? SResources.getString("p.certificates.any") : fingerprint});
      });
      this.updateButtons();
   }

   private void updateButtons() {
      this.removeButton.setEnabled(this.table.getSelectionCount() > 0);
   }

   private void addSite() {
      String address = new TextDialog(
            this.getShell(), DialogIcon.LOCK, SResources.getString("p.certificates.addHeading"), SResources.getString("p.certificates.addInfo"), "dlg.address", "", "b.add"
         )
         .withExample("nas.local:8443")
         .withValidator(text -> text.isEmpty() ? "" : TrustedSites.getSite(text) == null ? SResources.getString("p.certificates.invalid") : null)
         .ask();
      if (address != null) {
         this.sites.put(TrustedSites.getSite(address), TrustedSites.ANY_CERTIFICATE);
         this.showSites();
      }
   }

   private void removeSites() {
      for (TableItem item : this.table.getSelection()) {
         this.sites.remove(item.getText(0));
      }

      this.showSites();
   }

   public boolean performOk() {
      if (this.table != null) {
         TrustedSites.save(this.sites);
      }

      return super.performOk();
   }
}
