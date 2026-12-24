package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.layer.TypeFamily;
import dev.hodos.core.model.Finding;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EnumsGateTest {

  private final EnumsGate gate = new EnumsGate();

  @Test
  void threeValuesInTheSpecAndTwoInTheApiSchemaAreReportedNamingBothSourcesAndTheMissingValue() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(
                List.of(
                    new FieldFact(
                            "api",
                            "order",
                            "status",
                            Optional.of(TypeFamily.TEXT),
                            true,
                            new Span("api/openapi.yaml", 12, 12))
                        .holding(List.of("open", "paid"))
                        .node()),
                List.of(
                    new Edge(
                        new CanonicalId("orders#requirement:status"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#field:api:order.status"),
                        new Span("specs/orders/spec.md", 2, 2),
                        "Order.status",
                        "Order.status")),
                List.of()),
            Set.of(),
            Set.of(NodeKind.FIELD),
            Map.of(),
            Map.of(
                "specs/orders/spec.md",
                "# orders\nAn `Order.status` is one of `open`, `paid`, `closed`.\n"));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "enums",
                "specs/orders/spec.md",
                2,
                "values of `Order.status` in `api/openapi.yaml` differ from"
                    + " `specs/orders/spec.md`: `closed` missing"));
  }

  @Test
  void everyLayerHoldingTheConceptWithTheSameValuesReportsNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(
                List.of(
                    new FieldFact(
                            "schema",
                            "orders",
                            "status",
                            Optional.of(TypeFamily.TEXT),
                            false,
                            new Span("db/V1__orders.sql", 3, 3))
                        .holding(List.of("paid", "open"))
                        .node(),
                    new FieldFact(
                            "entity",
                            "orders",
                            "status",
                            Optional.of(TypeFamily.TEXT),
                            true,
                            new Span("src/Order.java", 8, 8))
                        .holding(List.of("OPEN", "PAID"))
                        .node()),
                List.of(
                    new Edge(
                        new CanonicalId("orders#requirement:status"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#field:schema:orders.status"),
                        new Span("specs/orders/spec.md", 2, 2),
                        "orders.status",
                        "orders.status"),
                    new Edge(
                        new CanonicalId("orders#requirement:status"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#field:entity:orders.status"),
                        new Span("specs/orders/spec.md", 2, 2),
                        "orders.status",
                        "orders.status")),
                List.of()),
            Set.of(),
            Set.of(NodeKind.FIELD),
            Map.of(),
            Map.of(
                "specs/orders/spec.md",
                "# orders\nAn `orders.status` is one of `open`, `paid`.\n"));

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void layerNotHoldingTheConceptIsLeftOutOfTheComparison() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(
                List.of(
                    new FieldFact(
                            "schema",
                            "orders",
                            "status",
                            Optional.of(TypeFamily.TEXT),
                            false,
                            new Span("db/V1__orders.sql", 3, 3))
                        .node(),
                    new FieldFact(
                            "entity",
                            "orders",
                            "status",
                            Optional.of(TypeFamily.TEXT),
                            true,
                            new Span("src/Order.java", 8, 8))
                        .holding(List.of("open", "paid"))
                        .node()),
                List.of(
                    new Edge(
                        new CanonicalId("orders#requirement:status"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#field:schema:orders.status"),
                        new Span("specs/orders/spec.md", 2, 2),
                        "orders.status",
                        "orders.status"),
                    new Edge(
                        new CanonicalId("orders#requirement:status"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#field:entity:orders.status"),
                        new Span("specs/orders/spec.md", 2, 2),
                        "orders.status",
                        "orders.status"),
                    new Edge(
                        new CanonicalId("orders#requirement:status"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#field:api:orders.status"),
                        new Span("specs/orders/spec.md", 2, 2),
                        "orders.status",
                        "orders.status")),
                List.of()),
            Set.of(),
            Set.of(NodeKind.FIELD),
            Map.of(),
            Map.of(
                "specs/orders/spec.md",
                "# orders\nAn `orders.status` is one of `open`, `paid`.\n"));

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void twoLayersDifferingWhereTheSpecListsNoValueAreReportedNamingBothAndTheExtraValue() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(
                List.of(
                    new FieldFact(
                            "schema",
                            "orders",
                            "status",
                            Optional.of(TypeFamily.TEXT),
                            false,
                            new Span("db/V1__orders.sql", 3, 3))
                        .holding(List.of("open", "paid", "refunded"))
                        .node(),
                    new FieldFact(
                            "entity",
                            "orders",
                            "status",
                            Optional.of(TypeFamily.TEXT),
                            true,
                            new Span("src/Order.java", 8, 8))
                        .holding(List.of("open", "paid"))
                        .node()),
                List.of(
                    new Edge(
                        new CanonicalId("orders#requirement:status"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#field:schema:orders.status"),
                        new Span("specs/orders/spec.md", 2, 2),
                        "orders.status",
                        "orders.status"),
                    new Edge(
                        new CanonicalId("orders#requirement:status"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#field:entity:orders.status"),
                        new Span("specs/orders/spec.md", 2, 2),
                        "orders.status",
                        "orders.status")),
                List.of()),
            Set.of(),
            Set.of(NodeKind.FIELD),
            Map.of(),
            Map.of("specs/orders/spec.md", "# orders\nEach order keeps its `orders.status`.\n"));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "enums",
                "specs/orders/spec.md",
                2,
                "values of `orders.status` in `src/Order.java` differ from `db/V1__orders.sql`:"
                    + " `refunded` missing"));
  }

  @Test
  void treeWithNoLayerGivesOneNoticeAndNoFinding() {
    FakeSpecTree tree = new FakeSpecTree(new Graph(List.of(), List.of(), List.of()), Set.of());

    assertThat(gate.run(tree).findings()).isEmpty();
    assertThat(gate.run(tree).notices())
        .containsExactly("no schema, entity or API schema was read, so no value set was checked");
  }
}
