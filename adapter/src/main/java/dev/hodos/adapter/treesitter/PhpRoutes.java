package dev.hodos.adapter.treesitter;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.LayerSource;
import dev.hodos.core.port.SourceQueries;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;

public final class PhpRoutes implements LayerSource {

  public static final String LAYER = "php";

  private final Set<NodeKind> kinds;
  private final Graph facts;

  public PhpRoutes(SourceQueries queries, SortedMap<String, String> sources) {
    try (QueryRun run = new QueryRun(queries, sources)) {
      List<Node> nodes = new ArrayList<>();
      SymfonyRoutes.read(run, nodes);
      LaminasRoutes.read(run, nodes);
      kinds = nodes.isEmpty() ? Set.of() : Set.of(NodeKind.OPERATION);
      facts = new Graph(nodes, List.of(), run.diagnostics());
    }
  }

  @Override
  public Set<NodeKind> kinds() {
    return kinds;
  }

  @Override
  public Graph facts() {
    return facts;
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    CanonicalId operation = RouteNodes.id(word);
    return facts.nodes().stream().map(Node::id).filter(operation::equals).findFirst();
  }
}
