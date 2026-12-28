package dev.hodos.core.index;

import dev.hodos.core.config.Caps;
import dev.hodos.core.graph.Graph;
import java.util.List;
import java.util.Map;

record TestVerbsBuilder(Index index) {

  Verbs verbs(Caps caps) {
    return new Verbs(
        index,
        new Reading(
            new FakeSpecTree(new Graph(List.of(), List.of(), List.of()), Map.of(), Map.of()),
            Dense::off),
        caps);
  }
}
