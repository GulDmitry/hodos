package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Map;
import java.util.Set;

final class TestCartPairBuilder {

  private final String drop;

  TestCartPairBuilder(String drop) {
    this.drop = drop;
  }

  FakeSpecTree build() {
    return new FakeSpecTree(
        new TestGraphBuilder()
            .node(
                new CanonicalId("cart#requirement:hold"),
                NodeKind.REQUIREMENT,
                new Span("cart/spec.md", 1, 2))
            .node(
                new CanonicalId("cart#requirement:drop"),
                NodeKind.REQUIREMENT,
                new Span("cart/spec.md", 3, 4))
            .mention("cart#requirement:hold", 2, "#term:order")
            .mention("cart#requirement:hold", 2, "#term:open")
            .mention("cart#requirement:drop", 4, "#term:order")
            .mention("cart#requirement:drop", 4, "#term:open")
            .build(),
        Set.of(),
        Set.of(NodeKind.REQUIREMENT),
        Map.of(),
        Map.of(
            "cart/spec.md",
            "### Requirement: Hold\nThe cart SHALL hold `open` orders.\n"
                + "### Requirement: Drop\n"
                + drop
                + "\n"));
  }
}
