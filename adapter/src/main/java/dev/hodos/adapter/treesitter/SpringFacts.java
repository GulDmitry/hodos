package dev.hodos.adapter.treesitter;

import dev.hodos.adapter.treesitter.QueryRun.Hit;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.LayerSource;
import dev.hodos.core.port.SourceQueries;
import dev.hodos.core.port.SourceQueries.Capture;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

public final class SpringFacts implements LayerSource {

  public static final String LAYER = "spring";
  public static final String VERB = "verb";
  public static final String PATH = "path";
  public static final String PERMISSION = "permission";
  public static final String UNRESOLVED = "unresolved";
  public static final String ADDRESS = "address";

  private final Set<NodeKind> kinds;
  private final Graph facts;

  public SpringFacts(SourceQueries queries, SortedMap<String, String> sources) {
    try (QueryRun run = new QueryRun(queries, sources)) {
      Constants constants = new Constants(run, "java");
      List<Node> nodes = new ArrayList<>();
      SpringMappings.read(run, constants, nodes);
      messages(run, constants, nodes);
      kinds = nodes.isEmpty() ? Set.of() : Set.of(NodeKind.OPERATION, NodeKind.MESSAGE);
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
    CanonicalId operation = id(NodeKind.OPERATION, word);
    return facts.nodes().stream().map(Node::id).filter(operation::equals).findFirst();
  }

  private static void messages(QueryRun run, Constants constants, List<Node> nodes) {
    for (Hit hit : run.hits("java", "spring/listeners")) {
      Capture address = hit.match().first("address").orElseThrow();
      boolean listener = hit.match().first("listener").isPresent();
      Optional<String> name = Literals.text(address.text(), constants.of(hit.file()));
      if (name.isEmpty()) {
        continue;
      }
      SortedMap<String, String> fields = new TreeMap<>();
      fields.put("direction", listener ? "consume" : "emit");
      fields.put(ADDRESS, name.get());
      fields.put(listener ? CallFacts.LISTENS : CallFacts.PUBLISHES, name.get());
      nodes.add(
          new Node(
              id(NodeKind.MESSAGE, name.get() + (listener ? "" : " (send)")),
              NodeKind.MESSAGE,
              LAYER,
              hit.match().first("decl").orElseThrow().span(),
              fields));
    }
  }

  static CanonicalId id(NodeKind kind, String word) {
    return CanonicalId.namespaced("", kind.label(), LAYER + ":" + word);
  }
}
