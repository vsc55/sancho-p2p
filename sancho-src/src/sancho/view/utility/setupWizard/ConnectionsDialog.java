package sancho.view.utility.setupWizard;

import java.util.List;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import sancho.core.Sancho;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;

/** The cores that Sancho can connect to. The caller connects to the selected one if the window returns OK. */
public class ConnectionsDialog extends HostFormDialog {
   private static final int SAVE_ID = IDialogConstants.CLIENT_ID;
   private final List<HostObject> hosts = HostObject.loadAll();
   private final int savedCount = this.hosts.size();
   private final boolean canOnlySave;
   private int selectedIndex;
   private HostList list;
   private Button deleteButton;
   private Button defaultButton;

   // The connections can be saved without connecting, unless Sancho is waiting for one.
   public ConnectionsDialog(Shell shell, int selectedIndex, boolean canOnlySave) {
      super(shell, SResources.getString("menu.tools.hostManager"));
      this.selectedIndex = selectedIndex < this.hosts.size() ? selectedIndex : 0;
      this.canOnlySave = canOnlySave;
      this.setHeader(DialogIcon.SERVER, SResources.getString("hm.connections"), SResources.getString("hm.connectionsInfo"));
   }

   public int getSelectedIndex() {
      return this.selectedIndex;
   }

   protected void createFields(Composite composite) {
      composite.setLayout(WidgetFactory.createGridLayout(4, 0, 0, 0, 0, false));
      Composite left = new Composite(composite, SWT.NONE);
      left.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 0, false));
      left.setLayoutData(new GridData(SWT.FILL, SWT.FILL, false, true, 1, 2));
      left.setBackground(left.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND));
      left.setBackgroundMode(SWT.INHERIT_DEFAULT);
      this.list = new HostList(left, this.hosts, this::select);
      createLine(left, 1);
      Composite buttons = new Composite(left, SWT.NONE);
      buttons.setLayout(WidgetFactory.createGridLayout(3, 10, 10, 6, 0, false));
      buttons.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      this.createListButton(buttons, "b.add", this::add);
      this.deleteButton = this.createListButton(buttons, "b.delete", this::delete);
      this.defaultButton = this.createListButton(buttons, "hm.useAlways", this::makeDefault);
      new Label(composite, SWT.SEPARATOR | SWT.VERTICAL).setLayoutData(new GridData(SWT.FILL, SWT.FILL, false, true, 1, 2));
      this.createHostFields(composite);
   }

   private Button createListButton(Composite composite, String labelKey, Runnable action) {
      Button button = new Button(composite, SWT.PUSH);
      button.setText(SResources.getString(labelKey));
      button.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      button.addListener(SWT.Selection, event -> action.run());
      return button;
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.OK_ID, SResources.getString("b.connect"), true);
      if (this.canOnlySave) {
         this.createButton(parent, SAVE_ID, SResources.getString("b.save"), false);
      }

      this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString(Sancho.hasLoaded() ? "b.cancel" : "b.quit"), false);
      this.select(this.selectedIndex);
   }

   protected String updateAcceptButton() {
      String problem = super.updateAcceptButton();
      if (this.getButton(SAVE_ID) != null) {
         this.getButton(SAVE_ID).setEnabled(problem == null);
      }

      return problem;
   }

   // The other connections are saved too, so none can have a problem.
   protected String validate() {
      String problem = validateHost(this.getShownHost());

      for (HostObject host : this.hosts) {
         String otherProblem = problem == null ? validateHost(host) : null;
         problem = otherProblem == null ? problem : format("hm.problem.other", this.getName(host), otherProblem);
      }

      return problem;
   }

   private String getName(HostObject host) {
      return host.description.isEmpty() ? host.getAddress() : host.description + " (" + host.getAddress() + ")";
   }

   protected void hostChanged() {
      this.list.update();
   }

   private void select(int index) {
      this.selectedIndex = index;
      this.list.select(index);
      this.deleteButton.setEnabled(index > 0);
      this.defaultButton.setEnabled(index > 0);
      this.showHost(this.hosts.get(index));
   }

   private void add() {
      this.hosts.add(new HostObject());
      this.select(this.hosts.size() - 1);
      this.focusHostname();
   }

   private void delete() {
      this.hosts.remove(this.selectedIndex);
      this.select(Math.min(this.selectedIndex, this.hosts.size() - 1));
   }

   private void makeDefault() {
      this.hosts.add(0, this.hosts.remove(this.selectedIndex));
      this.select(0);
   }

   protected void buttonPressed(int buttonId) {
      if (buttonId == SAVE_ID) {
         this.save();
         this.setReturnCode(SAVE_ID);
         this.close();
      } else {
         super.buttonPressed(buttonId);
      }
   }

   protected void okPressed() {
      this.save();
      super.okPressed();
   }

   private void save() {
      HostObject.saveAll(this.hosts, this.savedCount);
   }
}
