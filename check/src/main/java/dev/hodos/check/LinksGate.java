package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class LinksGate implements Gate {

  private static final String ID = "links";
  private static final String UNFOLLOWABLE = "unfollowable-link";

  private final SiteRoutes routes;

  public LinksGate(SiteRoutes routes) {
    this.routes = routes;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    Graph graph = tree.graph();
    Set<CanonicalId> ids = graph.nodes().stream().map(Node::id).collect(Collectors.toSet());
    Set<String> documents =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.DOCUMENT)
            .map(node -> node.id().value())
            .collect(Collectors.toSet());
    Stream<Finding> unreached =
        graph.edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.LINKS)
            .flatMap(edge ->
                routes.target(edge).stream()
                    .flatMap(to -> unreached(tree, documents, ids, to).stream())
                    .map(problem -> finding(edge, problem)));
    Stream<Finding> unfollowable =
        graph.diagnostics().stream()
            .filter(diagnostic -> UNFOLLOWABLE.equals(diagnostic.code()))
            .map(LinksGate::finding);
    return GateResult.of(
        Stream.concat(unreached, unfollowable)
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static Optional<String> unreached(
      SpecTree tree, Set<String> documents, Set<CanonicalId> ids, CanonicalId to) {
    String path = to.scope();
    boolean isDocument = documents.contains(path);
    if (!isDocument && !tree.holds(path)) {
      return Optional.of("reaches no file");
    }
    return to.local()
        .filter(_ -> isDocument && !ids.contains(to))
        .map(anchor -> "reaches no heading `" + anchor + "` in " + path);
  }

  private static Finding finding(Edge edge, String problem) {
    return new Finding(
        ID,
        edge.span().file(),
        edge.span().firstLine(),
        "link `" + edge.reference() + "` " + problem);
  }

  private static Finding finding(Diagnostic diagnostic) {
    return new Finding(
        ID,
        diagnostic.spans().getFirst().file(),
        diagnostic.spans().getFirst().firstLine(),
        "link `" + diagnostic.subject() + "` is not a link a reader can follow");
  }
}
