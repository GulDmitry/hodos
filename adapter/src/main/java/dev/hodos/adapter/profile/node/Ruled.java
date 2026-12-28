package dev.hodos.adapter.profile.node;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Node;
import java.util.List;
import java.util.Set;

public record Ruled(List<Built> built, List<Diagnostic> unmatched, Set<String> fired) {

  public Ruled {
    built = List.copyOf(built);
    unmatched = List.copyOf(unmatched);
    fired = Set.copyOf(fired);
  }

  public List<Node> nodes() {
    return built.stream().map(Built::node).toList();
  }
}
