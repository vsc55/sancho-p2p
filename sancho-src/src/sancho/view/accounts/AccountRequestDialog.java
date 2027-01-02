package sancho.view.accounts;

import java.util.function.Predicate;
import java.util.stream.Stream;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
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
import sancho.view.utility.dialogs.FormDialog;

/**
 * Base of the windows that send one request about users or groups. The window stays open until the
 * core answers, so a refused request can be corrected without typing everything again.
 */
abstract class AccountRequestDialog extends FormDialog implements MyObserver {
   private static final int NONE = -1;
   private static final int WAITING_DELAY = 400;
   protected final AccountCollection accounts;
   private int pendingRequest = NONE;
   private AccountResult result;
   private boolean notSaved;

   protected AccountRequestDialog(Shell shell, AccountCollection accounts, String title) {
      super(shell, title);
      this.accounts = accounts;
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
      Control area = super.createDialogArea(parent);
      this.accounts.addObserver(this);
      return area;
   }

   protected void changed() {
      if (this.pendingRequest == NONE) {
         super.changed();
      }
   }

   protected void okPressed() {
      this.getButton(IDialogConstants.OK_ID).setEnabled(false);
      this.showMessage("");
      this.pendingRequest = this.sendRequest();
      // The core almost always answers at once, and then the text would only flash.
      Shell shell = this.getShell();
      shell.getDisplay().timerExec(WAITING_DELAY, () -> {
         // The window of the users can close this one before the answer comes.
         if (this.pendingRequest != NONE && !shell.isDisposed()) {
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

   protected void createWideLabel(Composite composite, String text) {
      this.createWrappedLabel(composite, text, FormDialog.WIDTH_IN_CHARS, 2);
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
