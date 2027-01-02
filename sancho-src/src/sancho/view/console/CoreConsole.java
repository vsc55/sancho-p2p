package sancho.view.console;

import java.util.List;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.Shell;
import sancho.core.Sancho;
import sancho.model.mldonkey.CoreCommand;
import sancho.view.preferences.PreferenceLoader;

/** A console of the core, which proposes its commands and options while the user writes. */
public class CoreConsole extends Console {
   private ProposalPopup popup;
   private CommandProposals proposals;
   // The text was written by the user, not taken from the previous commands.
   private boolean typed;
   private boolean setting;
   // The user has chosen with the arrows, so Enter takes it instead of sending the line.
   private boolean moved;
   // The start of the line whose list the user has closed, until there is another word.
   private String closedStart;

   public CoreConsole(Composite parent, int style, ConsoleBuffer buffer) {
      super(parent, style, buffer);
      this.input.addListener(SWT.Modify, event -> {
         if (!this.setting) {
            this.typed = true;
            this.propose();
         }
      });
      this.input.addListener(SWT.Traverse, this::completeWithTab);
      this.input.addListener(SWT.FocusOut, event -> this.closeIfLeft());
      this.input.addListener(SWT.Resize, event -> this.close());
      Shell shell = this.input.getShell();
      Listener windowListener = event -> this.close();
      shell.addListener(SWT.Move, windowListener);
      shell.addListener(SWT.Resize, windowListener);
      this.input.addListener(SWT.Dispose, event -> {
         shell.removeListener(SWT.Move, windowListener);
         shell.removeListener(SWT.Resize, windowListener);
         this.disposePopup();
      });
   }

   private void propose() {
      String line = this.input.getText();
      if (line.isBlank() || !this.typed || !PreferenceLoader.loadBoolean("consoleProposeCommands") || !Sancho.hasCollectionFactory()) {
         this.closedStart = null;
         this.close();
         return;
      }

      List<CoreCommand> commands = Sancho.getCore().getConsoleMessage().getCommands().get(this::proposeLater);
      if (commands == null) {
         return;
      }

      this.proposals = CommandProposals.find(line, commands, Sancho.getCore().getOptionCollection().getOptions());
      if (!this.proposals.start().equals(this.closedStart)) {
         this.closedStart = null;
      }

      if (this.proposals.isEmpty() || this.closedStart != null) {
         this.close();
         return;
      }

      this.moved = false;
      this.getPopup().show(this.proposals);
   }

   // The core has answered which commands it has.
   private void proposeLater() {
      if (!this.input.isDisposed()) {
         this.input.getDisplay().asyncExec(() -> {
            if (!this.input.isDisposed() && this.input.isVisible()) {
               this.propose();
            }
         });
      }
   }

   private ProposalPopup getPopup() {
      if (this.popup == null) {
         this.popup = new ProposalPopup(this.input, proposal -> {
            this.complete(proposal);
            this.input.setFocus();
         });
      }

      return this.popup;
   }

   private boolean hasList() {
      return this.popup != null && this.popup.hasList();
   }

   private void complete(CommandProposals.Proposal proposal) {
      this.setInput(this.proposals.complete(proposal));
      this.typed = true;
      if (proposal.hasMore()) {
         this.propose();
      }
   }

   protected void setInput(String text) {
      this.setting = true;
      super.setInput(text);
      this.setting = false;
      this.typed = false;
      this.closedStart = null;
      this.close();
   }

   private void completeWithTab(Event event) {
      if (event.detail == SWT.TRAVERSE_TAB_NEXT && this.hasList()) {
         event.doit = false;
         event.detail = SWT.TRAVERSE_NONE;
         this.complete(this.popup.getSelection());
      }
   }

   protected boolean useKey(KeyEvent event) {
      if (this.popup == null || !this.popup.isVisible()) {
         return false;
      }

      if (event.keyCode == SWT.ESC) {
         this.closedStart = this.proposals.start();
         this.close();
         return true;
      }

      if (!this.hasList()) {
         return false;
      }

      switch (event.keyCode) {
         case SWT.ARROW_UP:
         case SWT.ARROW_DOWN:
            this.popup.move(event.keyCode == SWT.ARROW_UP ? -1 : 1);
            this.moved = true;
            event.doit = false;
            return true;
         case SWT.CR:
         case SWT.KEYPAD_CR:
            if (this.moved) {
               this.complete(this.popup.getSelection());
               event.doit = false;
               return true;
            }
      }

      return false;
   }

   // With a click in the list, the keyboard can leave the line for a moment.
   private void closeIfLeft() {
      this.input.getDisplay().asyncExec(() -> {
         if (this.popup != null && !this.popup.isActive() && !this.input.isDisposed() && !this.input.isFocusControl()) {
            this.close();
         }
      });
   }

   private void close() {
      if (this.popup != null) {
         this.popup.hide();
      }
   }

   private void disposePopup() {
      if (this.popup != null) {
         this.popup.dispose();
         this.popup = null;
      }
   }

   public void setInactive() {
      this.close();
      super.setInactive();
   }

   // The fonts and the colors of the list are of when it was created.
   public void updateDisplay() {
      super.updateDisplay();
      this.disposePopup();
   }
}
