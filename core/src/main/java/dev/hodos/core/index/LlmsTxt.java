package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.stream.Collectors;

public final class LlmsTxt {

  private LlmsTxt() {}

  public static String render(Index index) {
    List<IndexNode> requirements =
        index.nodes().stream().filter(node -> node.kind() == NodeKind.REQUIREMENT).toList();
    return "# Specifications\n\n> "
        + requirements.size()
        + " requirements, each its title, its source with its anchor and its summary.\n\n"
        + "## Requirements\n\n"
        + requirements.stream()
            .map(node ->
                "- ["
                    + node.title()
                    + "]("
                    + node.span().file()
                    + (node.anchor().isEmpty() ? "" : "#" + node.anchor())
                    + "): "
                    + node.summary()
                    + "\n")
            .collect(Collectors.joining());
  }
}
