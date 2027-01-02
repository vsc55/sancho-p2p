package sancho.view.statusline;

import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.widgets.Composite;
import sancho.utility.MyObservable;
import sancho.view.console.Console;
import sancho.view.console.ConsoleBuffer;
import sancho.view.console.ConsoleViewFrame;
import sancho.view.console.CoreConsole;
import sancho.view.utility.WidgetFactory;

public class StatusConsole implements IStatusItem {
   private Composite composite;
   private Composite pageContainer;
   private SashForm sashForm;
   private Console console;
   private ConsoleBuffer buffer;
   private ConsoleViewFrame viewFrame;
   private boolean isVisible;

   public StatusConsole(SashForm sashForm, Composite pageContainer, Composite composite, ConsoleBuffer buffer) {
      this.sashForm = sashForm;
      this.pageContainer = pageContainer;
      this.composite = composite;
      this.viewFrame = new ConsoleViewFrame(this.composite, "tab.console", "tab.console.buttonSmall", null);
      this.console = new CoreConsole(this.viewFrame.getChildComposite(), 0, buffer);
      this.isVisible = this.isVisible();
      this.buffer = buffer;
      buffer.observeCore();
   }

   public boolean isVisible() {
      return this.sashForm.getMaximizedControl() == null && !WidgetFactory.hasHiddenControl(this.sashForm);
   }

   public void toggleVisible() {
      this.setVisible(!this.isVisible);
   }

   public void setVisible(boolean visible) {
      WidgetFactory.toggleMaximizedSashFormControl(this.sashForm, this.pageContainer);
      this.isVisible = visible;
   }

   // If it was open, it opens again when it is no longer hidden.
   public void setHidden(boolean hidden) {
      if (hidden != WidgetFactory.hasHiddenControl(this.sashForm)) {
         WidgetFactory.setSashFormControlHidden(this.sashForm, this.composite, hidden);
         this.isVisible = this.isVisible();
      }
   }

   public void update(MyObservable observable, Object value, int id) {
   }

   public void updateDisplay() {
      this.viewFrame.updateDisplay();
      this.console.updateDisplay();
   }

   public void setConnected(boolean connected) {
      if (connected) {
         this.buffer.observeCore();
      }
   }
}
