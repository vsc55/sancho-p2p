package sancho.view.console;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import sancho.model.mldonkey.CoreCommand;
import sancho.model.mldonkey.Option;

/** What can follow a text in the console of the core: names to complete its last word, or the parameters of its command. */
record CommandProposals(String start, String word, List<Proposal> proposals, boolean areOptions, Hint hint) {
   record Proposal(String name, String detail, String summary, boolean hasMore) {
   }

   // The parameter that is being written is the one in "current".
   record Hint(String command, List<String> parameters, int current, String description) {
   }

   private static final Set<String> OPTION_COMMANDS = Set.of("set", "voo");
   private static final Set<String> HELP_COMMANDS = Set.of("help", "?", "man");
   private static final String SEPARATOR = "   ";
   private static final Pattern SECRET_OPTION = Pattern.compile("passw(or)?d", Pattern.CASE_INSENSITIVE);

   static CommandProposals find(String line, List<CoreCommand> commands, List<Option> options) {
      int wordStart = 0;
      boolean quoted = false;
      List<String> previous = new ArrayList<>();

      for (int i = 0; i < line.length(); i++) {
         char character = line.charAt(i);
         if (character == '"') {
            quoted = !quoted;
         } else if (Character.isWhitespace(character) && !quoted) {
            if (i > wordStart) {
               previous.add(line.substring(wordStart, i));
            }

            wordStart = i + 1;
         }
      }

      String word = line.substring(wordStart);
      List<Proposal> proposals = List.of();
      boolean areOptions = false;
      if (previous.isEmpty()) {
         proposals = findNames(word, commands, CoreCommand::name, command -> toProposal(command, !command.parameters().isEmpty()));
      } else if (previous.size() == 1 && OPTION_COMMANDS.contains(previous.get(0))) {
         boolean change = previous.get(0).equals("set");
         List<Option> usable = options.stream().filter(option -> !change || option.canChange()).toList();
         proposals = findNames(word, usable, Option::getName, option -> toProposal(option, change));
         areOptions = true;
      } else if (previous.size() == 1 && HELP_COMMANDS.contains(previous.get(0))) {
         proposals = findNames(word, commands, CoreCommand::name, command -> toProposal(command, false));
      }

      Hint hint = proposals.isEmpty() && !previous.isEmpty() ? findHint(previous, commands, options) : null;
      return new CommandProposals(line.substring(0, wordStart), word, proposals, areOptions, hint);
   }

   boolean isEmpty() {
      return this.proposals.isEmpty() && this.hint == null;
   }

   String complete(Proposal proposal) {
      return this.start + proposal.name() + (proposal.hasMore() ? " " : "");
   }

   // First the ones that start with the word. With only one letter, there would be too many of the others.
   private static <T> List<Proposal> findNames(String word, List<T> items, Function<T, String> toName, Function<T, Proposal> toProposal) {
      if (word.isEmpty()) {
         return List.of();
      }

      String wanted = word.toLowerCase(Locale.ROOT);
      return items.stream()
         .filter(item -> {
            int position = toName.apply(item).toLowerCase(Locale.ROOT).indexOf(wanted);
            return position == 0 || position > 0 && word.length() > 1;
         })
         .sorted(
            Comparator.<T, Boolean>comparing(item -> !toName.apply(item).toLowerCase(Locale.ROOT).startsWith(wanted)).thenComparing(toName)
         )
         .map(toProposal)
         .toList();
   }

   private static Proposal toProposal(CoreCommand command, boolean hasMore) {
      return new Proposal(command.name(), command.parameters(), getFirstLine(command.description()), hasMore);
   }

   private static Proposal toProposal(Option option, boolean hasMore) {
      return new Proposal(option.getName(), getValueText(option), getFirstLine(option.getDescription()), hasMore);
   }

   // The console of the core shows a password only to who asks for it.
   private static String getValueText(Option option) {
      boolean hidden = option.getValue() == null || SECRET_OPTION.matcher(option.getName()).find();
      return hidden ? "" : "= " + toOneLine(option.getValue());
   }

   private static Hint findHint(List<String> previous, List<CoreCommand> commands, List<Option> options) {
      String name = previous.get(0);
      CoreCommand command = commands.stream().filter(item -> item.name().equals(name)).findFirst().orElse(null);
      if (command == null || command.parameters().isEmpty()) {
         return null;
      }

      List<String> parameters = splitParameters(command.parameters());
      String description = command.description().lines().map(String::strip).filter(line -> !line.isEmpty()).collect(Collectors.joining(SEPARATOR));
      if (previous.size() == 2 && name.equals("set")) {
         description = options.stream()
            .filter(option -> option.getName().equals(previous.get(1)))
            .map(option -> Stream.of(getValueText(option), toOneLine(option.getDescription())).filter(text -> !text.isEmpty()).collect(Collectors.joining(SEPARATOR)))
            .findFirst()
            .orElse(description);
      }

      return new Hint(name, parameters, Math.min(previous.size(), parameters.size()) - 1, description);
   }

   // "<admin: true|false> [<group>]": the spaces inside of a parameter do not split it.
   private static List<String> splitParameters(String text) {
      List<String> parameters = new ArrayList<>();
      int depth = 0;
      int start = 0;
      for (int i = 0; i <= text.length(); i++) {
         char character = i < text.length() ? text.charAt(i) : ' ';
         if (character == '<' || character == '[') {
            depth++;
         } else if (character == '>' || character == ']') {
            depth--;
         } else if (i == text.length() || character == ' ' && depth == 0) {
            if (i > start) {
               parameters.add(text.substring(start, i));
            }

            start = i + 1;
         }
      }

      return parameters;
   }

   private static String getFirstLine(String text) {
      return text.strip().lines().findFirst().orElse("").strip();
   }

   private static String toOneLine(String text) {
      return text.strip().replaceAll("\\s+", " ");
   }
}
