package sancho.model.mldonkey;

import java.util.ArrayList;
import java.util.List;

/** The console commands that this core has. They do not change in a connection, so it is asked only once, the first time. */
public class CoreCommands {
   private static final String COMMAND = "longhelp";
   // The core does not list the ones about the help.
   private static final List<CoreCommand> HELP_COMMANDS = List.of(
      new CoreCommand("help", "<command>", "help on a command"),
      new CoreCommand("longhelp", "[<text>]", "all commands, or the ones that contain a text")
   );
   private final ConsoleMessage console;
   private final List<Runnable> waiting = new ArrayList<>();
   private List<CoreCommand> commands;
   private boolean asked;

   CoreCommands(ConsoleMessage console) {
      this.console = console;
   }

   // Null if the core has not answered yet: onReady is called then, in another thread.
   public List<CoreCommand> get(Runnable onReady) {
      boolean ask;
      synchronized (this) {
         if (this.commands != null) {
            return this.commands;
         }

         this.waiting.add(onReady);
         ask = !this.asked;
         this.asked = true;
      }

      if (ask) {
         this.console.ask(COMMAND, this::read);
      }

      return null;
   }

   private void read(String answer) {
      List<CoreCommand> read = CoreCommand.parseHelp(answer);
      if (!read.isEmpty()) {
         read.addAll(HELP_COMMANDS);
      }

      List<Runnable> ready;
      synchronized (this) {
         this.commands = List.copyOf(read);
         ready = List.copyOf(this.waiting);
         this.waiting.clear();
      }

      ready.forEach(Runnable::run);
   }
}
