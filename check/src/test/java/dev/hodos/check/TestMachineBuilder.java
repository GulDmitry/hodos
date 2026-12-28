package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Map;

final class TestMachineBuilder {

  private final TestGraphBuilder graph = new TestGraphBuilder();

  TestMachineBuilder state(String entity, String name, String kind, int line) {
    graph.node(
        CanonicalId.namespaced("", "state", entity + "-" + name),
        NodeKind.STATE,
        new Span("states.md", line, line),
        Map.of("entity", entity, "title", name, "kind", kind));
    return this;
  }

  TestMachineBuilder transition(String entity, String from, String to, int line) {
    graph.node(
        CanonicalId.namespaced("", "transition", entity + "-" + from + "-" + to),
        NodeKind.TRANSITION,
        new Span("states.md", line, line),
        Map.of("entity", entity, "from", from, "to", to));
    return this;
  }

  TestGraphBuilder graph() {
    return graph;
  }
}
