package dev.hodos.cli;

import dev.hodos.core.index.Verb;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import picocli.CommandLine;
import picocli.CommandLine.Help;
import picocli.CommandLine.Help.Ansi.Text;
import picocli.CommandLine.Help.ColorScheme;
import picocli.CommandLine.Model.CommandSpec;

final class HelpGroups {

  private static final int NAME_WIDTH = 14;

  private HelpGroups() {}

  static Map<String, List<String>> groups() {
    Map<String, List<String>> groups = new LinkedHashMap<>();
    groups.put("Check", List.of("check", "review", "advise", "diff", "impact"));
    groups.put(
        "Find",
        List.of(
            Verb.INDEX.label(),
            Verb.ROUTE.label(),
            Verb.SEARCH.label(),
            Verb.OPEN.label(),
            Verb.NEIGHBOURS.label(),
            "export"));
    groups.put("Serve", List.of("mcp", "serve", "source"));
    groups.put("Measure", List.of("nav", "proof"));
    groups.put("Format", List.of("profile", "app-index", "org"));
    groups.put("Install", List.of("completion"));
    return groups;
  }

  static void install(CommandLine root) {
    List<String> grouped =
        groups().values().stream().flatMap(List::stream).collect(Collectors.toList());
    root.getSubcommands().keySet().stream()
        .filter(name -> !grouped.contains(name) && !"help".equals(name))
        .findFirst()
        .ifPresent(name -> {
          throw new IllegalStateException("Command in no help group: " + name);
        });
    root.getCommandSpec()
        .usageMessage()
        .sectionMap()
        .put(CommandLine.Model.UsageMessageSpec.SECTION_KEY_COMMAND_LIST, HelpGroups::render);
  }

  static String firstSentence(String description) {
    int end = description.indexOf(". ");
    return end < 0 ? description : description.substring(0, end + 1);
  }

  private static String render(Help help) {
    ColorScheme scheme = help.colorScheme();
    Map<String, CommandLine> subcommands = help.commandSpec().subcommands();
    StringBuilder out = new StringBuilder();
    groups()
        .forEach((heading, names) -> {
          out.append(System.lineSeparator())
              .append(heading)
              .append(':')
              .append(System.lineSeparator());
          names.forEach(
              name -> out.append(row(scheme, name, Objects.requireNonNull(subcommands.get(name)))));
        });
    return out.toString();
  }

  private static String row(ColorScheme scheme, String name, CommandLine command) {
    CommandSpec spec = command.getCommandSpec();
    String described =
        spec.usageMessage().description().length == 0 ? "" : spec.usageMessage().description()[0];
    Text label = scheme.commandText(name);
    return "  "
        + label
        + " ".repeat(Math.max(1, NAME_WIDTH - name.length()))
        + firstSentence(described)
        + System.lineSeparator()
        + String.join(
            "",
            Arrays.stream(spec.usageMessage().footer())
                .map(line -> "  " + line + System.lineSeparator())
                .toList());
  }
}
