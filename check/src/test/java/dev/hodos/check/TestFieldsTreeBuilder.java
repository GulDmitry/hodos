package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.layer.TypeFamily;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

final class TestFieldsTreeBuilder {

  FakeSpecTree totalInSchemaAndEntity(Optional<TypeFamily> entityType) {
    return new FakeSpecTree(
        new Graph(
            List.of(
                new FieldFact(
                        "schema",
                        "orders",
                        "total",
                        Optional.of(TypeFamily.DECIMAL),
                        true,
                        new Span("db/V1__orders.sql", 4, 4))
                    .node(),
                new FieldFact(
                        "entity",
                        "orders",
                        "total",
                        entityType,
                        true,
                        new Span("src/Order.java", 14, 14))
                    .node()),
            List.of(
                new Edge(
                    new CanonicalId("orders#requirement:totals"),
                    EdgeKind.SPECIFIES,
                    new CanonicalId("#field:schema:orders.total"),
                    new Span("specs/orders/spec.md", 2, 2),
                    "orders.total",
                    "orders.total"),
                new Edge(
                    new CanonicalId("orders#requirement:totals"),
                    EdgeKind.SPECIFIES,
                    new CanonicalId("#field:entity:orders.total"),
                    new Span("specs/orders/spec.md", 2, 2),
                    "orders.total",
                    "orders.total")),
            List.of()),
        Set.of(),
        Set.of(NodeKind.FIELD),
        Map.of(),
        Map.of("specs/orders/spec.md", "# orders\nAn order SHALL keep its `orders.total`.\n"));
  }
}
