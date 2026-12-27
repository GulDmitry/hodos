package dev.hodos.adapter.treesitter;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.port.LayerSource;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

abstract class TableFacts implements LayerSource {

  private final Set<String> tables = new TreeSet<>();
  private final String layer;
  private Set<NodeKind> kinds = Set.of();
  private Graph facts = new Graph(List.of(), List.of(), List.of());

  TableFacts(String layer) {
    this.layer = layer;
  }

  final void table(String name) {
    tables.add(name);
  }

  final void found(List<Node> nodes, QueryRun run, Set<NodeKind> kindsWhenFound) {
    kinds = nodes.isEmpty() ? Set.of() : kindsWhenFound;
    facts = new Graph(nodes, List.of(), run.diagnostics());
  }

  @Override
  public final Set<NodeKind> kinds() {
    return kinds;
  }

  @Override
  public final Graph facts() {
    return facts;
  }

  @Override
  public final Optional<CanonicalId> named(String word) {
    return FieldFact.named(layer, tables, word);
  }
}
