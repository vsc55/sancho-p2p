package sancho.view.utility.setupWizard;

import java.io.File;
import java.util.List;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.utility.SwissArmy;
import sancho.view.preferences.PreferenceLoader;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;

/** The steps of the first start. The last one is the default connection. */
public class SetupWizardDialog extends HostFormDialog {
   private static final int WELCOME = 0;
   private static final int OWN_CORE = 1;
   private static final int CONNECTION = 2;
   private static final String[] STEP_KEYS = {"hm.step.welcome", "hm.step.ownCore", "hm.step.connection"};
   private final List<HostObject> hosts = HostObject.loadAll();
   private final Label[] stepLabels = new Label[STEP_KEYS.length];
   private final Composite[] pages = new Composite[STEP_KEYS.length];
   private int page = WELCOME;
   private Text program;

   public SetupWizardDialog(Shell shell) {
      super(shell, SResources.getString("hm.setupTitle"));
      this.setHeader(DialogIcon.GEAR, SResources.getString("hm.welcome"), SResources.getString("hm.welcomeInfo"));
   }

   protected void createHeader(Composite parent) {
      super.createHeader(parent);
      createLine(parent, 1);
      Composite steps = new Composite(parent, SWT.NONE);
      steps.setLayout(WidgetFactory.createGridLayout(STEP_KEYS.length, MARGIN, 8, 16, 0, false));
      steps.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      steps.setBackground(steps.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND));
      steps.setBackgroundMode(SWT.INHERIT_DEFAULT);

      for (int i = 0; i < STEP_KEYS.length; i++) {
         Label label = new Label(steps, SWT.NONE);
         label.setText(escape(i + 1 + ". " + SResources.getString(STEP_KEYS[i])));
         // The current step is bold, and the others must not move.
         label.setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DIALOG_FONT));
         GridData gridData = new GridData();
         gridData.widthHint = label.computeSize(SWT.DEFAULT, SWT.DEFAULT).x;
         label.setLayoutData(gridData);
         this.stepLabels[i] = label;
      }
   }

   protected void createFields(Composite composite) {
      composite.setLayout(WidgetFactory.createGridLayout(2, 0, 0, 0, 0, false));
      Composite welcome = this.createPage(composite, WELCOME);
      this.createWrappedLabel(welcome, format("hm.welcomeText", SResources.getString("menu.tools.hostManager")), WIDTH_IN_CHARS, 2);
      Composite panel = this.createPanel(welcome, DialogIcon.FILE, getLabelText("hm.prefFile"));
      this.createWrappedLabel(panel, PreferenceLoader.getPrefFile(), WIDTH_IN_CHARS, 2);
      Composite ownCore = this.createPage(composite, OWN_CORE);
      this.createWrappedLabel(ownCore, SResources.getString("hm.ownCoreText"), WIDTH_IN_CHARS, 2);
      this.program = this.createPathText(
         ownCore, "hm.program", PreferenceLoader.loadString("coreExecutable"), () -> new FileDialog(this.getShell(), SWT.OPEN).open()
      );
      this.program.setMessage(SWT.getPlatform().equals("win32") ? "C:\\mldonkey\\mlnet.exe" : "/home/me/bin/mlnet");
      this.createHostFields(this.createPage(composite, CONNECTION));
   }

   private Composite createPage(Composite composite, int index) {
      Composite pageComposite = new Composite(composite, SWT.NONE);
      pageComposite.setLayout(WidgetFactory.createGridLayout(2, index == CONNECTION ? 0 : MARGIN, index == CONNECTION ? 0 : 14, 10, 8, false));
      pageComposite.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 2, 1));
      this.pages[index] = pageComposite;
      return pageComposite;
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.BACK_ID, SResources.getString("b.back"), false);
      this.createButton(parent, IDialogConstants.OK_ID, SResources.getString("b.next"), true);
      this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString("b.quit"), false);
      this.showHost(this.hosts.get(0));
      this.showPage(WELCOME);
   }

   private void showPage(int index) {
      this.page = index;
      if (index == WELCOME) {
         this.changeHeader(DialogIcon.GEAR, SResources.getString("hm.welcome"), SResources.getString("hm.welcomeInfo"));
      } else if (index == OWN_CORE) {
         this.changeHeader(DialogIcon.POWER, SResources.getString("hm.ownCore"), SResources.getString("hm.ownCoreInfo"));
      } else {
         this.changeHeader(DialogIcon.SERVER, SResources.getString("hm.where"), SResources.getString("hm.whereInfo"));
      }

      for (int i = 0; i < this.pages.length; i++) {
         boolean current = i == index;
         setShown(this.pages[i], current);
         Label label = this.stepLabels[i];
         Color background = label.getParent().getBackground();
         label.setFont(current ? JFaceResources.getFontRegistry().getBold(JFaceResources.DIALOG_FONT) : JFaceResources.getDialogFont());
         label.setForeground(current ? Tone.NORMAL.getColor(background) : mix(label.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND), background, 65));
      }

      this.getButton(IDialogConstants.BACK_ID).setEnabled(index > WELCOME);
      Button nextButton = this.getButton(IDialogConstants.OK_ID);
      nextButton.setText(SResources.getString(index == CONNECTION ? "b.connect" : "b.next"));
      this.setTestButtonsShown(index == CONNECTION);
      this.fitHeight();
      this.changed();
      if (index == WELCOME) {
         nextButton.setFocus();
      } else if (index == OWN_CORE) {
         this.program.setFocus();
      } else {
         this.focusHostname();
      }
   }

   protected String validate() {
      return this.page == CONNECTION ? validateHost(this.getShownHost()) : null;
   }

   protected String getWarning() {
      if (this.page == OWN_CORE) {
         String path = SwissArmy.replaceEnvVars(this.program.getText().trim());
         return path.isEmpty() || new File(path).isFile() ? "" : SResources.getString("hm.warning.program");
      } else {
         return this.page == CONNECTION ? super.getWarning() : "";
      }
   }

   protected void buttonPressed(int buttonId) {
      if (buttonId == IDialogConstants.BACK_ID) {
         this.showPage(this.page - 1);
      } else {
         super.buttonPressed(buttonId);
      }
   }

   protected void okPressed() {
      if (this.page < CONNECTION) {
         this.showPage(this.page + 1);
      } else {
         PreferenceLoader.getPreferenceStore().setValue("coreExecutable", this.program.getText().trim());
         HostObject.saveAll(this.hosts, this.hosts.size());
         super.okPressed();
      }
   }
}
