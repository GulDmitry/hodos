package dev.hodos.advise;

import dev.hodos.core.graph.Node;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** The facts a generated fact page lists, one a row led by its id. */
final class FactRows {

  private static final Pattern ROW = Pattern.compile("^\\| `([^`]+)` \\|", Pattern.MULTILINE);

  private FactRows() {}

  static List<Node> on(SpecTree tree, String page) {
    Map<String, Node> byId =
        tree.graph().nodes().stream()
            .collect(
                Collectors.toMap(node -> node.id().value(), Function.identity(), (one, _) -> one));
    Matcher row = ROW.matcher(tree.text(page).orElse(""));
    return row.results().map(each -> byId.get(each.group(1))).filter(Objects::nonNull).toList();
  }
}
