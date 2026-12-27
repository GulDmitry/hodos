package dev.hodos.cli;

import dev.hodos.adapter.openspec.OpenSpecFormat;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.org.draft.DraftRequest;
import dev.hodos.core.port.SpecTree;
import java.util.List;

final class DraftRequests {

  private static final int TOKEN_CAP = 6000;

  private DraftRequests() {}

  static DraftRequest of(String capability, SpecTree tree, String page, String store) {
    List<Node> nodes = tree.graph().nodes();
    return new DraftRequest(
        capability,
        tree.text(page).orElse(""),
        names(nodes, NodeKind.CONTAINER, "description"),
        names(nodes, NodeKind.COPY_KEY, ""),
        names(nodes, NodeKind.TEST, ""),
        nodes.stream()
            .filter(node -> node.kind() == NodeKind.TERM)
            .filter(node -> node.span().file().startsWith(store + "/"))
            .map(node -> node.id().value())
            .toList(),
        TOKEN_CAP,
        new OpenSpecFormat());
  }

  private static List<String> names(List<Node> nodes, NodeKind kind, String field) {
    return nodes.stream()
        .filter(node -> node.kind() == kind)
        .filter(node -> field.isEmpty() || !node.fields().getOrDefault(field, "").isBlank())
        .map(node ->
            field.isEmpty()
                ? node.id().value()
                : node.id().value() + ": " + node.fields().get(field))
        .toList();
  }
}
