package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.GraphBuilder;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.layer.TypeFamily;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

final class TestLayerBuilder {

  private final GraphBuilder graph = new GraphBuilder();

  TestLayerBuilder droppingExport() {
    return node("dialect/changes#change:drop-export", NodeKind.CHANGE)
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

  TestLayerBuilder node(String id, NodeKind kind) {
    return node(new Node(new CanonicalId(id), kind, "spec", new Span(id, 1, 1)));
  }

  TestLayerBuilder node(Node node) {
    graph.add(new Fragment(List.of(node), List.of(), List.of()));
    return this;
  }

  TestLayerBuilder repository(String name) {
    return node(
        new Node(
            new CanonicalId("#repository:" + name),
            NodeKind.REPOSITORY,
            "architecture",
            new Span(name, 1, 1)));
  }

  TestLayerBuilder integerField(String layer, String table, String column, Span span) {
    return node(
        new FieldFact(layer, table, column, Optional.of(TypeFamily.INTEGER), false, span).node());
  }

  TestLayerBuilder textField(
      String layer, String table, String column, boolean nullable, Span span, String... values) {
    return node(
        new FieldFact(layer, table, column, Optional.of(TypeFamily.TEXT), nullable, span)
            .holding(List.of(values))
            .node());
  }

  TestLayerBuilder uiState(String state, Span span, String route, String key) {
    return node(
        new Node(
            new CanonicalId("#ui-state:" + state),
            NodeKind.UI_STATE,
            "ui",
            span,
            new TreeMap<>(Map.of("route", route, Node.KEY, key))));
  }

  TestLayerBuilder copyKey(String locale, String key, Span span) {
    return node(
        new Node(
            new CanonicalId("#copy-key:" + locale + "/" + key),
            NodeKind.COPY_KEY,
            "copy",
            span,
            new TreeMap<>(Map.of(Node.LOCALE, locale, Node.KEY, key))));
  }

  TestLayerBuilder specifies(String from, Span span, String to, String reference) {
    return edge(
        new Edge(
            new CanonicalId(from),
            EdgeKind.SPECIFIES,
            new CanonicalId(to),
            span,
            reference,
            reference));
  }

  TestLayerBuilder edge(Edge edge) {
    graph.add(new Fragment(List.of(), List.of(edge), List.of()));
    return this;
  }

  Graph build() {
    return graph.build();
  }
}
