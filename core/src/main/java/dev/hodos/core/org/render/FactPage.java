package dev.hodos.core.org.render;

import dev.hodos.core.graph.NodeKind;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** The reference page of one capability: a table a fact kind, a row a fact, sorted by id. */
final class FactPage {

  private static final String CUT = "...";

  private final int nodeChars;

  FactPage(int nodeChars) {
    this.nodeChars = nodeChars;
  }

  String render(Capability capability) {
    StringBuilder page =
        new StringBuilder(
            "# %s facts\n\n%d facts read from code and contracts; none is written intent.\n"
                .formatted(capability.name(), capability.facts().size()));
    Map<NodeKind, List<Fact>> kinds = new EnumMap<>(NodeKind.class);
    capability.facts().stream()
        .sorted(Comparator.comparing(Fact::id))
        .forEach(fact -> kinds.computeIfAbsent(fact.kind(), _ -> new ArrayList<>()).add(fact));
    kinds.forEach((kind, facts) -> {
      page.append(
          "\n## %s\n\n| Id | Name | Source | Summary |\n|----|------|--------|---------|\n"
              .formatted(heading(kind)));
      facts.forEach(fact -> page.append(row(fact)).append('\n'));
    });
    if (!capability.dependencies().isEmpty()) {
      page.append("\n## Depends on\n\n");
      capability.dependencies().stream()
          .sorted()
          .forEach(dependency -> page.append("- %s\n".formatted(dependency)));
    }
    if (!capability.links().isEmpty()) {
      page.append("\n## Named in other contexts\n\n");
      Map<String, Integer> homes = new TreeMap<>();
      capability
          .links()
          .forEach(link -> homes.merge(link.store() + "/" + link.capability(), 1, Integer::sum));
      homes.forEach((home, count) ->
          page.append(
              "- %d %s [%s](../../../%s/facts.md)\n"
                  .formatted(
                      count, count == 1 ? "fact is homed in" : "facts are homed in", home, home)));
    }
    return page.toString();
  }

  // The written file also holds the generated mark line.
  int lines(Capability capability) {
    return (int) render(capability).lines().count() + 1;
  }

  private String row(Fact fact) {
    String head = "| `" + fact.id() + "` | " + cell(fact.name()) + " | `" + fact.path() + "` | ";
    String summary = cell(fact.summary());
    int room = nodeChars - head.length() - 2;
    if (summary.length() > room) {
      summary = room > CUT.length() ? summary.substring(0, room - CUT.length()) + CUT : "";
    }
    return head + summary + " |";
  }

  private static String cell(String text) {
    return text.replace("|", "\\|").replace('\n', ' ');
  }

  private static String heading(NodeKind kind) {
    String label = kind.label().replace('-', ' ');
    return label.substring(0, 1).toUpperCase(Locale.ROOT) + label.substring(1);
  }
}
