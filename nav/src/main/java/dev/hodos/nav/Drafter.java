package dev.hodos.nav;

import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.Origin;
import dev.hodos.core.port.History;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class Drafter {

  public static final String OWES = "nav#requirement:cases-are-drafted-from-archived-changes";

  private final History history;

  public Drafter(History history) {
    this.history = history;
  }

  public List<Case> draft(SpecTree tree) {
    Graph graph = tree.graph();
    return graph.nodes().stream()
        .filter(node ->
            node.kind() == NodeKind.CHANGE && "true".equals(node.fields().get(Node.ARCHIVED)))
        .flatMap(change -> drafted(tree, change).stream())
        .toList();
  }

  private Optional<Case> drafted(SpecTree tree, Node change) {
    List<Edge> touched =
        tree.graph().edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.SPECIFIES && edge.from().equals(change.id()))
            .toList();
    List<String> gold =
        touched.stream()
            .filter(edge -> !"true".equals(edge.attributes().get(Edge.REMOVES)))
            .map(edge -> edge.to().value())
            .distinct()
            .sorted()
            .toList();
    if (gold.isEmpty()) {
      return Optional.empty();
    }
    String file = change.span().file();
    String local = change.id().local().orElse(change.id().value());
    return tree.document(file)
        .flatMap(proposal ->
            TaskText.of(
                proposal,
                Stream.of(
                        touched.stream().map(Edge::text),
                        gold.stream(),
                        touched.stream().flatMap(edge -> oldTitle(tree.graph(), edge)))
                    .flatMap(names -> names)
                    .distinct()
                    .toList()))
        .map(task ->
            new Case(
                local.substring(local.indexOf(':') + 1),
                task,
                gold,
                gold.size() == 1 ? CaseClass.SINGLE : CaseClass.SEVERAL,
                Optional.of(OWES),
                Optional.empty(),
                new Origin(Optional.empty(), pinned(file, touched), true)));
  }

  private static Stream<String> oldTitle(Graph graph, Edge edge) {
    return Optional.ofNullable(edge.attributes().get(Edge.RENAMED_FROM)).stream()
        .map(old ->
            graph.nodes().stream()
                .filter(node -> node.id().value().equals(old))
                .findFirst()
                .map(node -> node.fields().getOrDefault("title", old))
                .orElse(old));
  }

  private Optional<String> pinned(String file, List<Edge> touched) {
    return history
        .first(file)
        .flatMap(first ->
            touched.stream()
                    .anyMatch(
                        edge -> edge.declares() || edge.attributes().containsKey(Edge.RENAMED_FROM))
                ? Optional.of(first.commit())
                : first.parent());
  }
}
