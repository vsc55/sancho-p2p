package sancho.view.accounts;

import java.util.function.Predicate;
import java.util.stream.Stream;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import sancho.core.Sancho;
import sancho.model.mldonkey.Account;
import sancho.model.mldonkey.AccountCollection;
import sancho.model.mldonkey.AccountGroup;
import sancho.model.mldonkey.AccountResult;
import sancho.utility.MyObservable;
import sancho.utility.MyObserver;
import sancho.view.utility.SResources;
import sancho.view.utility.WidgetFactory;
import sancho.view.utility.dialogs.DialogIcon;
import sancho.view.utility.dialogs.HeaderDialog;

/**
 * Base of the windows that send one request about users or groups. The window stays open until the
 * core answers, so a refused request can be corrected without typing everything again.
 */
abstract class AccountRequestDialog extends HeaderDialog implements MyObserver {
   private static final int NONE = -1;
   private static final int WIDTH_IN_CHARS = 60;
   private static final int WAITING_DELAY = 400;
   protected final AccountCollection accounts;
   private Canvas messageIcon;
   private Label messageLabel;
   private int pendingRequest = NONE;
   private AccountResult result;
   private boolean notSaved;

   protected AccountRequestDialog(Shell shell, AccountCollection accounts, String title) {
      super(shell, title);
      this.accounts = accounts;
   }

   protected abstract void createFields(Composite composite);

   // The text of the problem, which can be empty, or null if the request can be sent.
   protected abstract String validate();

   // What can be done, but has a consequence that is easy to miss.
   protected String getWarning() {
      return "";
   }

   // Whether the connected user would stop being an administrator with these groups. Only another one can undo it.
   protected boolean losesPermission(Account account, Predicate<AccountGroup> member) {
      return this.accounts.isOwn(account.getName()) && account.isAdmin() && !account.isBuiltIn() && Stream.of(this.accounts.getGroups()).noneMatch(member);
   }

   // Returns the number of the request.
   protected abstract int sendRequest();

   // Whether sendRequest has to be called again before closing the window.
   protected boolean hasMoreRequests() {
      return false;
   }

   // Null if the window was cancelled.
   public AccountResult getResult() {
      return this.result;
   }

   // The change is made, but a restart of the core can lose it.
   public boolean isNotSaved() {
      return this.notSaved;
   }

   // What has been done, once the window is closed.
   public String getDoneMessage() {
      return this.notSaved ? this.getDoneText() + " " + SResources.getString("ac.notSaved") : this.getDoneText();
   }

   protected String getDoneText() {
      return this.result.getMessage();
   }

   protected Control createDialogArea(Composite parent) {
      Composite composite = (Composite)super.createDialogArea(parent);
      this.createFields(composite);
      Composite message = new Composite(composite, SWT.NONE);
      message.setLayout(WidgetFactory.createGridLayout(2, 0, 0, 6, 0, false));
      message.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, false, 2, 1));
      this.messageIcon = DialogIcon.WARNING.createCanvas(message, 16, this.getProblemColor(composite));
      this.messageLabel = new Label(message, SWT.WRAP);
      GridData gridData = new GridData(SWT.FILL, SWT.FILL, true, true);
      gridData.widthHint = this.convertWidthInCharsToPixels(WIDTH_IN_CHARS);
      gridData.heightHint = Math.max(16, this.convertHeightInCharsToPixels(1));
      this.messageLabel.setLayoutData(gridData);
      this.showMessage("");
      this.accounts.addObserver(this);
      return composite;
   }

   private Color getProblemColor(Control control) {
      return Tone.DANGER.getColor(control.getBackground());
   }

   protected void createButtonsForButtonBar(Composite parent) {
      super.createButtonsForButtonBar(parent);
      // An empty window is not wrong yet: only disable the button, without a complaint.
      this.updateAcceptButton();
   }

   private String updateAcceptButton() {
      String problem = this.validate();
      this.getButton(IDialogConstants.OK_ID).setEnabled(problem == null);
      return problem;
   }

   protected void changed() {
      if (this.getButton(IDialogConstants.OK_ID) != null && this.pendingRequest == NONE) {
         String problem = this.updateAcceptButton();
         this.showProblem(problem == null ? this.getWarning() : problem);
      }
   }

   protected void okPressed() {
      this.getButton(IDialogConstants.OK_ID).setEnabled(false);
      this.showMessage("");
      this.pendingRequest = this.sendRequest();
      // The core almost always answers at once, and then the text would only flash.
      this.getShell().getDisplay().timerExec(WAITING_DELAY, () -> {
         if (this.pendingRequest != NONE && !this.messageLabel.isDisposed()) {
            this.showMessage(SResources.getString("ac.waiting"));
         }
      });
   }

   public boolean close() {
      this.accounts.deleteObserver(this);
      return super.close();
   }

   public void update(MyObservable observable, final Object arg, int flags) {
      final Shell shell = this.getShell();
      if ((arg instanceof AccountResult || arg == this.accounts) && shell != null && !shell.isDisposed()) {
         shell.getDisplay().asyncExec(() -> {
            if (!shell.isDisposed()) {
               if (arg == this.accounts) {
                  this.accountsChanged();
                  if (this.pendingRequest == NONE) {
                     this.updateAcceptButton();
                  }
               } else {
                  this.onResult((AccountResult)arg);
               }
            }
         });
      }
   }

   // The core has sent the list of users and groups again.
   protected void accountsChanged() {
   }

   private void onResult(AccountResult result) {
      if (result.getRequest() == this.pendingRequest) {
         this.pendingRequest = NONE;
         this.notSaved |= result.isNotSaved();
         if (result.isDone() && this.hasMoreRequests()) {
            this.pendingRequest = this.sendRequest();
         } else if (result.isDone()) {
            this.result = result;
            super.okPressed();
         } else {
            this.getButton(IDialogConstants.OK_ID).setEnabled(true);
            this.showProblem(this.getMessage(result));
         }
      }
   }

   // The core names the user or group of the request, which is not always the one the problem is about.
   protected String getMessage(AccountResult result) {
      return result.getMessage();
   }

   protected void showMessage(String text) {
      this.showText(text, false);
   }

   protected void showProblem(String text) {
      this.showText(text, !text.isEmpty());
   }

   private void showText(String text, boolean problem) {
      this.messageIcon.setVisible(problem);
      ((GridData)this.messageIcon.getLayoutData()).exclude = !problem;
      this.messageLabel.setForeground(problem ? this.getProblemColor(this.messageLabel) : null);
      this.messageLabel.setText(escape(text));
      this.messageLabel.getParent().layout();
      this.growForMessage();
   }

   // There is always one line for the message. A longer one makes the window taller, and it stays so.
   private void growForMessage() {
      int width = this.messageLabel.getSize().x;
      GridData gridData = (GridData)this.messageLabel.getLayoutData();
      int missing = width == 0 ? 0 : this.messageLabel.computeSize(width, SWT.DEFAULT).y - gridData.heightHint;
      if (missing > 0) {
         gridData.heightHint += missing;
         Shell shell = this.getShell();
         shell.setSize(shell.getSize().x, shell.getSize().y + missing);
         shell.layout(true, true);
      }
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

   protected void createWideLabel(Composite composite, String text) {
      this.createWrappedLabel(composite, text, WIDTH_IN_CHARS, 2);
   }

   // For the header: an administrator or a regular user, and their downloads.
   protected static String describe(Account account) {
      return format(account.isAdmin() ? "ac.header.admin" : "ac.header.user", toText(account.getDownloads()));
   }

   protected static String describe(AccountGroup group) {
      return format("ac.header.group", toText(group.getMembers()), toText(group.getDownloads()));
   }

   // The core does not always tell the count.
   static String toText(int count) {
      return count < 0 ? "-" : String.valueOf(count);
   }

   protected static String getHost() {
      return Sancho.getCoreFactory().getHostname();
   }

   // What is still empty is not wrong, so it has no text.
   protected static String validatePasswords(Text password, Text repeated) {
      if (password.getText().isEmpty() || repeated.getText().isEmpty()) {
         return "";
      } else if (!AccountCollection.isValidPassword(password.getText())) {
         return SResources.getString("ac.error.6");
      } else {
         return password.getText().equals(repeated.getText()) ? null : SResources.getString("ac.differentPasswords");
      }
   }
}
