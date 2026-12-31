package sancho.view.accounts;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.model.mldonkey.AccountCollection;
import sancho.model.mldonkey.AccountResult;
import sancho.utility.MyObservable;
import sancho.utility.MyObserver;
import sancho.utility.VersionInfo;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;

/**
 * Base of the windows that send one request about users or groups. The window stays open until the
 * core answers, so a refused request can be corrected without typing everything again.
 */
abstract class AccountRequestDialog extends Dialog implements MyObserver {
   private static final int NONE = -1;
   protected final AccountCollection accounts;
   private final String title;
   private Label messageLabel;
   private int pendingRequest = NONE;
   private AccountResult result;

   protected AccountRequestDialog(Shell shell, AccountCollection accounts, String title) {
      super(shell);
      this.accounts = accounts;
      this.title = title;
   }

   protected abstract void createFields(Composite composite);

   // The text of the problem, which can be empty, or null if the request can be sent.
   protected abstract String validate();

   // Returns the number of the request.
   protected abstract int sendRequest();

   // Null if the window was cancelled.
   public AccountResult getResult() {
      return this.result;
   }

   protected void configureShell(Shell shell) {
      super.configureShell(shell);
      shell.setImage(VersionInfo.getProgramIcon());
      shell.setText(this.title);
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      composite.setLayout(WidgetFactory.createGridLayout(2, 10, 10, 10, 6, false));
      this.createFields(composite);
      this.messageLabel = new Label(composite, SWT.WRAP);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, false, 2, 1);
      gridData.widthHint = this.convertWidthInCharsToPixels(60);
      gridData.heightHint = this.convertHeightInCharsToPixels(this.getMessageLines());
      this.messageLabel.setLayoutData(gridData);
      this.accounts.addObserver(this);
      return composite;
   }

   protected void createButtonsForButtonBar(Composite parent) {
      this.createButton(parent, IDialogConstants.OK_ID, SResources.getString("b.ok"), true);
      this.createButton(parent, IDialogConstants.CANCEL_ID, SResources.getString("b.cancel"), false);
      // An empty window is not wrong yet: only disable the button, without a complaint.
      this.getButton(IDialogConstants.OK_ID).setEnabled(this.validate() == null);
   }

   protected void changed() {
      Button okButton = this.getButton(IDialogConstants.OK_ID);
      if (okButton != null && this.pendingRequest == NONE) {
         String problem = this.validate();
         okButton.setEnabled(problem == null);
         this.showMessage(problem == null ? "" : problem);
      }
   }

   protected void okPressed() {
      this.getButton(IDialogConstants.OK_ID).setEnabled(false);
      this.showMessage(SResources.getString("ac.waiting"));
      this.pendingRequest = this.sendRequest();
   }

   public boolean close() {
      this.accounts.deleteObserver(this);
      return super.close();
   }

   public void update(MyObservable observable, final Object arg, int flags) {
      final Shell shell = this.getShell();
      if (arg instanceof AccountResult && shell != null && !shell.isDisposed()) {
         shell.getDisplay().asyncExec(new Runnable() {
            public void run() {
               if (!shell.isDisposed()) {
                  AccountRequestDialog.this.onResult((AccountResult)arg);
               }
            }
         });
      }
   }

   private void onResult(AccountResult result) {
      if (result.getRequest() == this.pendingRequest) {
         this.pendingRequest = NONE;
         if (result.isDone()) {
            this.result = result;
            super.okPressed();
         } else {
            this.getButton(IDialogConstants.OK_ID).setEnabled(true);
            this.showMessage(this.getMessage(result));
         }
      }
   }

   // The core names the user or group of the request, which is not always the one the problem is about.
   protected String getMessage(AccountResult result) {
      return result.getMessage();
   }

   // The space for the message, which is there from the start so that the window does not change its size.
   protected int getMessageLines() {
      return 3;
   }

   protected void showMessage(String text) {
      this.messageLabel.setText(escape(text));
   }

   protected Text createText(Composite composite, String labelKey, String value, int style) {
      this.createLabel(composite, labelKey);
      Text text = new Text(composite, SWT.BORDER | style);
      text.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      text.setText(value);
      ModifyListener listener = event -> this.changed();
      text.addModifyListener(listener);
      return text;
   }

   protected Label createLabel(Composite composite, String labelKey) {
      Label label = new Label(composite, SWT.NONE);
      label.setText(SResources.getString(labelKey));
      return label;
   }

   protected void createWideLabel(Composite composite, String text) {
      Label label = new Label(composite, SWT.WRAP);
      label.setText(escape(text));
      GridData gridData = new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1);
      gridData.widthHint = this.convertWidthInCharsToPixels(60);
      label.setLayoutData(gridData);
   }

   protected static String validatePasswords(Text password, Text repeated) {
      if (!AccountCollection.isValidPassword(password.getText())) {
         return SResources.getString("ac.error.6");
      } else {
         return password.getText().equals(repeated.getText()) ? null : SResources.getString("ac.differentPasswords");
      }
   }

   // A label takes "&" as the mark of a shortcut key, and a name can have one.
   static String escape(String text) {
      return text.replace("&", "&&");
   }

   static String format(String key, String name) {
      return SResources.getString(key).replace("{0}", name);
   }
}
