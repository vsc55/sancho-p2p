package sancho.view.accounts;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CLabel;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.core.CoreFactory;
import sancho.core.Sancho;
import sancho.model.mldonkey.Account;
import sancho.model.mldonkey.AccountCollection;
import sancho.model.mldonkey.AccountResult;
import sancho.utility.MyObservable;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;

/**
 * The own data of a user who is not an administrator. They change their mail and password here. The groups, the folder
 * and the limit are only shown, because only an administrator can change them.
 */
class ProfileDialog extends AccountRequestDialog {
   private static final int MARGIN = 16;
   private static final int INITIAL_SIZE = 46;
   private static final RGB INITIAL_BACKGROUND = new RGB(31, 122, 61);
   private final CoreFactory coreFactory = Sancho.getCoreFactory();
   private final Account account;
   private Text mailText;

   ProfileDialog(Shell shell, AccountCollection accounts, Account account) {
      super(shell, accounts, SResources.getString("menu.tools.profile"));
      this.account = account;
   }

   protected Control createDialogArea(Composite parent) {
      this.createHeader(parent);
      createLine(parent);
      Composite composite = (Composite)super.createDialogArea(parent);
      composite.setLayout(WidgetFactory.createGridLayout(2, MARGIN, 14, 10, 8, false));
      return composite;
   }

   private void createHeader(Composite parent) {
      Composite header = new Composite(parent, SWT.NONE);
      header.setLayout(WidgetFactory.createGridLayout(2, MARGIN, 12, 12, 0, false));
      header.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      Color background = header.getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND);
      Color foreground = header.getDisplay().getSystemColor(SWT.COLOR_LIST_FOREGROUND);
      header.setBackground(background);
      header.setBackgroundMode(SWT.INHERIT_DEFAULT);
      String name = this.account.getName();
      Canvas initialCanvas = new Canvas(header, SWT.NO_FOCUS | SWT.DOUBLE_BUFFERED);
      GridData gridData = new GridData(SWT.BEGINNING, SWT.CENTER, false, false, 1, 2);
      gridData.widthHint = INITIAL_SIZE;
      gridData.heightHint = INITIAL_SIZE;
      initialCanvas.setLayoutData(gridData);
      initialCanvas.addPaintListener(event -> paintInitial(event.gc, name.substring(0, name.offsetByCodePoints(0, 1)).toUpperCase()));
      Label nameLabel = new Label(header, SWT.NONE);
      nameLabel.setFont(JFaceResources.getHeaderFont());
      nameLabel.setForeground(foreground);
      nameLabel.setText(escape(name));
      nameLabel.setLayoutData(new GridData(SWT.FILL, SWT.END, true, true));
      Label hostLabel = new Label(header, SWT.NONE);
      hostLabel.setForeground(mix(foreground, background, 65));
      hostLabel.setText(escape(format("ac.profile.host", this.coreFactory.getHostname())));
      hostLabel.setLayoutData(new GridData(SWT.FILL, SWT.BEGINNING, true, true));
   }

   private static void paintInitial(GC gc, String initial) {
      gc.setAntialias(SWT.ON);
      gc.setBackground(new Color(INITIAL_BACKGROUND));
      gc.fillOval(0, 0, INITIAL_SIZE, INITIAL_SIZE);
      gc.setForeground(gc.getDevice().getSystemColor(SWT.COLOR_WHITE));
      gc.setFont(JFaceResources.getHeaderFont());
      Point size = gc.textExtent(initial, SWT.DRAW_TRANSPARENT);
      gc.drawText(initial, (INITIAL_SIZE - size.x) / 2, (INITIAL_SIZE - size.y) / 2, SWT.DRAW_TRANSPARENT);
   }

   protected void createFields(Composite composite) {
      this.mailText = this.createText(composite, "ac.mail", this.account.getMail(), SWT.NONE);
      this.mailText.setMessage(SResources.getString("ac.noMail"));
      this.createLabel(composite, "ac.password");
      Button passwordButton = new Button(composite, SWT.PUSH);
      passwordButton.setText(SResources.getString("ac.button.changePassword"));
      passwordButton.addListener(SWT.Selection, event -> this.changePassword());
      this.createAdministratorPanel(composite);
      this.coreFactory.addObserver(this);
   }

   private void createAdministratorPanel(Composite parent) {
      Composite panel = new Composite(parent, SWT.NONE);
      panel.setLayout(WidgetFactory.createGridLayout(2, 12, 10, 20, 10, true));
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1);
      gridData.verticalIndent = 6;
      panel.setLayoutData(gridData);
      Color foreground = panel.getForeground();
      Color background = parent.getBackground();
      panel.setBackground(mix(foreground, background, 5));
      panel.setBackgroundMode(SWT.INHERIT_DEFAULT);
      Color borderColor = mix(foreground, background, 18);
      panel.addPaintListener(event -> {
         Point size = panel.getSize();
         event.gc.setForeground(borderColor);
         event.gc.drawRectangle(0, 0, size.x - 1, size.y - 1);
      });
      CLabel titleLabel = new CLabel(panel, SWT.NONE);
      titleLabel.setMargins(0, 0, 0, 0);
      titleLabel.setImage(SResources.getImage("lock"));
      titleLabel.setText(SResources.getString("ac.profile.administrator"));
      titleLabel.setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DIALOG_FONT));
      titleLabel.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
      String none = SResources.getString("ac.noGroup");
      String groups = String.join(", ", this.account.getGroups());
      String defaultGroup = this.account.getDefaultGroup();
      String commitDir = this.account.getCommitDir();
      int maxDownloads = this.account.getMaxDownloads();
      this.createValue(panel, "ac.groups", groups.isEmpty() ? none : groups);
      this.createValue(panel, "ac.defaultGroup", defaultGroup.isEmpty() ? none : defaultGroup);
      this.createValue(panel, "ac.commitDir", commitDir.isEmpty() ? SResources.getString("ac.usualFolder") : commitDir);
      this.createValue(panel, "ac.maxDownloads.profile", maxDownloads == 0 ? SResources.getString("ac.noLimit") : String.valueOf(maxDownloads));
   }

   private void createValue(Composite panel, String labelKey, String value) {
      Composite cell = new Composite(panel, SWT.NONE);
      cell.setLayout(WidgetFactory.createGridLayout(1, 0, 0, 0, 1, false));
      cell.setLayoutData(new GridData(SWT.FILL, SWT.BEGINNING, true, false));
      Label nameLabel = new Label(cell, SWT.NONE);
      nameLabel.setText(SResources.getString(labelKey).replace(":", ""));
      nameLabel.setForeground(mix(panel.getForeground(), panel.getBackground(), 70));
      Label valueLabel = new Label(cell, SWT.WRAP);
      valueLabel.setText(escape(value));
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false);
      gridData.widthHint = this.convertWidthInCharsToPixels(25);
      valueLabel.setLayoutData(gridData);
   }

   protected Control createButtonBar(Composite parent) {
      createLine(parent);
      Composite buttonBar = (Composite)super.createButtonBar(parent);
      ((GridLayout)buttonBar.getLayout()).marginWidth = MARGIN;
      return buttonBar;
   }

   protected void createButtonsForButtonBar(Composite parent) {
      super.createButtonsForButtonBar(parent);
      this.getButton(IDialogConstants.OK_ID).setText(SResources.getString("b.save"));
   }

   private static void createLine(Composite parent) {
      new Label(parent, SWT.SEPARATOR | SWT.HORIZONTAL).setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
   }

   // The colors come from the system, which can have a dark theme.
   private static Color mix(Color foreground, Color background, int percent) {
      return new Color(
         (foreground.getRed() * percent + background.getRed() * (100 - percent)) / 100,
         (foreground.getGreen() * percent + background.getGreen() * (100 - percent)) / 100,
         (foreground.getBlue() * percent + background.getBlue() * (100 - percent)) / 100
      );
   }

   protected int getMessageLines() {
      return 2;
   }

   private void changePassword() {
      PasswordDialog dialog = new PasswordDialog(this.getShell(), this.accounts, this.account.getName());
      dialog.open();
      AccountResult result = dialog.getResult();
      // The connection can be lost meanwhile, which closes this window too.
      if (result != null && this.getShell() != null) {
         this.showMessage(result.getMessage());
      }
   }

   // Nothing to save is not a problem to explain, so it has no text.
   protected String validate() {
      return this.mailText.getText().trim().equals(this.account.getMail()) ? "" : null;
   }

   // The request has all the values. An administrator can have changed the others since the window was opened.
   protected int sendRequest() {
      Account current = this.accounts.getOwnAccount() == null ? this.account : this.accounts.getOwnAccount();
      return this.accounts.editAccount(
         current.getName(), current.getGroups(), current.getDefaultGroup(), this.mailText.getText().trim(), current.getCommitDir(), current.getMaxDownloads()
      );
   }

   public void update(MyObservable observable, Object arg, int flags) {
      final Shell shell = this.getShell();
      if (observable != this.coreFactory) {
         super.update(observable, arg, flags);
      } else if (Boolean.FALSE.equals(arg) && shell != null && !shell.isDisposed()) {
         shell.getDisplay().asyncExec(() -> {
            if (!shell.isDisposed()) {
               this.close();
            }
         });
      }
   }

   public boolean close() {
      this.coreFactory.deleteObserver(this);
      return super.close();
   }
}
