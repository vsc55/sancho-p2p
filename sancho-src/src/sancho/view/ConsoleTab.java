package sancho.view;

import org.eclipse.swt.widgets.Composite;
import sancho.view.console.Console;
import sancho.view.console.ConsoleViewFrame;
import sancho.view.console.CoreConsole;
import sancho.view.utility.AbstractTab;

public class ConsoleTab extends AbstractTab {
   private Console console;

   public ConsoleTab(MainWindow mainWindow, String name) {
      super(mainWindow, name);
   }

   protected void createContents(Composite composite) {
      ConsoleViewFrame consoleViewFrame = new ConsoleViewFrame(composite, "tab.console", "tab.console.buttonSmall", this);
      this.addViewFrame(consoleViewFrame);
      this.console = new CoreConsole(consoleViewFrame.getChildComposite(), 0, this.getMainWindow().getConsoleBuffer());
   }

   public void setInActive() {
      super.setInActive();
      this.console.setInactive();
   }

   public void setActive() {
      super.setActive();
      this.console.setActive();
      this.console.setFocus();
   }

   public void updateDisplay() {
      super.updateDisplay();
      this.console.updateDisplay();
   }

   public void dispose() {
      this.console.dispose();
      super.dispose();
   }
}
