package dev.hodos.core.index;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * The routes of an index, found while its segments stream past: a route is a glob a capability
 * governs. Only the capabilities and the governing edges are kept, never a segment.
 */
public final class RouteCollector {

  private static final String GLOB = "glob:";

  private final Set<String> capabilities = new TreeSet<>();
  private final List<IndexEdge> governing = new ArrayList<>();

  public void see(Segment segment) {
    see(segment.nodes(), segment.edges());
  }

  void see(List<IndexNode> nodes, List<IndexEdge> edges) {
    nodes.stream()
        .filter(node -> node.kind() == NodeKind.CAPABILITY)
        .forEach(node -> capabilities.add(node.id()));
    edges.stream()
        .filter(edge -> edge.kind() == EdgeKind.GOVERNS)
        .filter(edge -> glob(edge.to()).isPresent())
        .forEach(governing::add);
  }

  public List<Route> routes() {
    return governing.stream()
        .filter(edge -> capabilities.contains(edge.from()))
        .flatMap(edge -> glob(edge.to()).map(glob -> new Route(glob, edge.from())).stream())
        .toList();
  }

  private static Optional<String> glob(String id) {
    return new CanonicalId(id)
        .local()
        .filter(local -> local.startsWith(GLOB))
        .map(local -> local.substring(GLOB.length()));
  }
}
