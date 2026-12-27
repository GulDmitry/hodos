package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.PageGate;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecPage;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

public final class LinksGate implements PageGate {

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
  public GateResult run(SpecTree tree, String path) {
    SpecPage page = tree.page(path);
    Stream<Finding> unreached =
        page.edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.LINKS)
            .flatMap(edge ->
                routes.target(edge).stream()
                    .flatMap(to -> unreached(tree, to).stream())
                    .map(problem -> finding(edge, problem)));
    Stream<Finding> unfollowable =
        page.diagnostics().stream()
            .filter(diagnostic -> UNFOLLOWABLE.equals(diagnostic.code()))
            .map(LinksGate::finding);
    return GateResult.of(
        Stream.concat(unreached, unfollowable)
            .sorted(Comparator.comparingInt(Finding::line))
            .toList());
  }

  private static Optional<String> unreached(SpecTree tree, CanonicalId to) {
    String path = to.scope();
    SpecPage target = tree.page(path);
    boolean isDocument =
        target.nodes().stream()
            .anyMatch(node -> node.kind() == NodeKind.DOCUMENT && node.id().value().equals(path));
    if (!isDocument && !tree.holds(path)) {
      return Optional.of("reaches no file");
    }
    return to.local()
        .filter(_ -> isDocument && target.nodes().stream().noneMatch(node -> node.id().equals(to)))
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
