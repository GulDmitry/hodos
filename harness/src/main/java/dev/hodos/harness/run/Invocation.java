package dev.hodos.harness.run;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

// A mode's arguments: `<mode> [points|N%|reset|refused] [pace] [message]`. A pace follows a budget;
// a last argument that
// leaves the rest a valid call is the opening message.
public record Invocation(
    String mode, String budgetOption, String budgetValue, String pace, Optional<String> message) {

  private static final Pattern MODE = Pattern.compile("todo|support");
  private static final Pattern PACE = Pattern.compile("balanced|turbo");
  private static final Pattern NUMBER = Pattern.compile("\\d+(\\.\\d+)?");
  private static final int LONGEST = 3;

  public static Optional<Invocation> parse(List<String> arguments) {
    Optional<Invocation> whole =
        arguments.size() == LONGEST + 1 ? Optional.empty() : parsed(arguments, Optional.empty());
    if (whole.isPresent() || arguments.size() < 2) {
      return whole;
    }
    return parsed(arguments.subList(0, arguments.size() - 1), Optional.of(arguments.getLast()));
  }

  private static Optional<Invocation> parsed(List<String> arguments, Optional<String> message) {
    if (arguments.isEmpty()
        || arguments.size() > LONGEST
        || !MODE.matcher(arguments.get(0)).matches()) {
      return Optional.empty();
    }
    String budget = arguments.size() > 1 ? arguments.get(1) : "5";
    String pace = arguments.size() > 2 ? arguments.get(2) : "balanced";
    if (!PACE.matcher(pace).matches()) {
      return Optional.empty();
    }
    return budget(budget)
        .map(option ->
            new Invocation(arguments.get(0), option.name(), option.value(), pace, message));
  }

  private static Optional<Option> budget(String argument) {
    if (NUMBER.matcher(argument).matches()) {
      return Optional.of(new Option("--start", argument));
    }
    if (argument.endsWith("%")
        && NUMBER.matcher(argument.substring(0, argument.length() - 1)).matches()) {
      return Optional.of(new Option("--until", argument.substring(0, argument.length() - 1)));
    }
    return switch (argument) {
      case "reset" -> Optional.of(new Option("--until-reset", "-"));
      case "refused" -> Optional.of(new Option("--until-refused", "-"));
      case null, default -> Optional.empty();
    };
  }

  private record Option(String name, String value) {}
}
