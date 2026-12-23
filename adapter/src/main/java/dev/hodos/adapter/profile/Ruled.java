package dev.hodos.adapter.profile;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Node;
import java.util.List;
import java.util.Set;

record Ruled(List<Built> built, List<Diagnostic> unmatched, Set<String> fired) {

  Ruled {
    built = List.copyOf(built);
    unmatched = List.copyOf(unmatched);
    fired = Set.copyOf(fired);
  }

  List<Node> nodes() {
    return built.stream().map(Built::node).toList();
  }
}
