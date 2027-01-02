package sancho.model.mldonkey;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A console command of the core, with the help that the core has for it, always in English. */
public record CoreCommand(String name, String parameters, String description) {
   // "   Driver/Sharing:". The lines that continue a help start with a tab.
   private static final Pattern SECTION = Pattern.compile(" +\\S.*:\\s*");
   private static final Pattern COMMAND = Pattern.compile("([\\w!?+.-]+)(?:\\s+(.*))?");

   // The answer to the command "longhelp". Empty if the core refused it.
   static List<CoreCommand> parseHelp(String answer) {
      List<CoreCommand> commands = new ArrayList<>();
      boolean inSection = false;
      String name = null;
      StringBuilder help = new StringBuilder();

      for (String line : answer.split("\\r?\\n")) {
         Matcher command = COMMAND.matcher(line);
         boolean isSection = SECTION.matcher(line).matches();
         if (isSection || inSection && command.matches()) {
            addCommand(commands, name, help);
            inSection = true;
            name = isSection ? null : command.group(1);
            help.setLength(0);
            help.append(isSection || command.group(2) == null ? "" : command.group(2));
         } else {
            help.append('\n').append(line.strip());
         }
      }

      addCommand(commands, name, help);
      return commands;
   }

   private static void addCommand(List<CoreCommand> commands, String name, StringBuilder help) {
      if (name != null) {
         String text = help.toString().strip();
         int length = getParametersLength(text);
         commands.add(new CoreCommand(name, text.substring(0, length).strip(), text.substring(length).replaceFirst("^:", "").strip()));
      }
   }

   // "<user> [<group>] : help". A parameter can have a colon too, and a help without parameters may not have it.
   private static int getParametersLength(String help) {
      if (!help.startsWith("<") && !help.startsWith("[")) {
         return 0;
      }

      int depth = 0;
      for (int i = 0; i < help.length(); i++) {
         char character = help.charAt(i);
         if (character == '<' || character == '[') {
            depth++;
         } else if (character == '>' || character == ']') {
            depth--;
         } else if (character == ':' && depth == 0) {
            return i;
         }
      }

      return help.length();
   }
}
