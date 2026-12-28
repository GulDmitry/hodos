package dev.hodos.nav;

import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.Origin;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class EdgeCases {

  public static final String OWES = "nav#requirement:cases-are-drafted-from-edges";

  private final Set<EdgeKind> kinds;

  public EdgeCases(Set<EdgeKind> kinds) {
    this.kinds = kinds;
  }

  public List<Case> draft(SpecTree tree) {
    Set<String> requirements =
        tree.graph().nodes().stream()
            .filter(node -> node.kind() == NodeKind.REQUIREMENT)
            .map(node -> node.id().value())
            .collect(Collectors.toSet());
    return tree.graph().nodes().stream()
        .filter(node -> node.kind() != NodeKind.REQUIREMENT)
        .flatMap(node -> drafted(node, tree, requirements).stream())
        .toList();
  }

  private Optional<Case> drafted(Node node, SpecTree tree, Set<String> requirements) {
    List<String> gold =
        tree.graph().edges().stream()
            .filter(edge -> edge.from().equals(node.id()) && kinds.contains(edge.kind()))
            .filter(edge -> !"true".equals(edge.attributes().get(Edge.REMOVES)))
            .map(edge -> edge.to().value())
            .filter(requirements::contains)
            .distinct()
            .sorted()
            .toList();
    String task =
        TaskText.without(
            node.fields().getOrDefault("title", ""),
            Stream.concat(
                    gold.stream(),
                    tree.graph().nodes().stream()
                        .filter(each -> gold.contains(each.id().value()))
                        .map(each -> each.fields().getOrDefault("title", "")))
                .filter(name -> !name.isBlank())
                .toList());
    if (gold.isEmpty() || task.isEmpty()) {
      return Optional.empty();
    }
    return Optional.of(
        new Case(
            node.id()
                .value()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", ""),
            task,
            gold,
            gold.size() == 1 ? CaseClass.SINGLE : CaseClass.SEVERAL,
            Optional.of(OWES),
            Optional.empty(),
            new Origin(Optional.empty(), Optional.empty(), true)));
  }
}
