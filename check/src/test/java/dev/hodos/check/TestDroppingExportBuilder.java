package dev.hodos.check;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;

final class TestDroppingExportBuilder {

  TestLayerBuilder layer() {
    return new TestLayerBuilder()
        .node("dialect/changes#change:drop-export", NodeKind.CHANGE)
        .node("orders#requirement:orders-are-exported", NodeKind.REQUIREMENT)
        .edge(
            new TestLayerEdgesBuilder()
                .removes(
                    "dialect/changes#change:drop-export",
                    new Span("changes/drop-export/specs/orders/spec.md", 3, 3),
                    "orders#requirement:orders-are-exported",
                    "Orders are exported"))
        .edge(
            new TestLayerEdgesBuilder()
                .unresolved(
                    "orders#requirement:orders-are-exported",
                    new Span("specs/orders/spec.md", 12, 12),
                    "#operation:GET /exports",
                    "GET /exports"));
  }
}
