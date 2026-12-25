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
  void valuesOfTheSpecAndTheApiSchemaDifferingAreReportedNamingBothSourcesMissingAndExtra() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestLayerBuilder()
                .textField(
                    "api",
                    "order",
                    "status",
                    true,
                    new Span("api/openapi.yaml", 12, 12),
                    "open",
                    "paid",
                    "void")
                .specifies(
                    "orders#requirement:status",
                    new Span("specs/orders/spec.md", 2, 2),
                    "#field:api:order.status",
                    "Order.status")
                .build(),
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
                    + " `specs/orders/spec.md`: `closed` missing; `void` extra"));
  }

  @Test
  void everyLayerHoldingTheConceptWithTheSameValuesReportsNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestLayerBuilder()
                .textField(
                    "schema",
                    "orders",
                    "status",
                    false,
                    new Span("db/V1__orders.sql", 3, 3),
                    "paid",
                    "open")
                .textField(
                    "entity",
                    "orders",
                    "status",
                    true,
                    new Span("src/Order.java", 8, 8),
                    "OPEN",
                    "PAID")
                .specifies(
                    "orders#requirement:status",
                    new Span("specs/orders/spec.md", 2, 2),
                    "#field:schema:orders.status",
                    "orders.status")
                .specifies(
                    "orders#requirement:status",
                    new Span("specs/orders/spec.md", 2, 2),
                    "#field:entity:orders.status",
                    "orders.status")
                .build(),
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
            new TestLayerBuilder()
                .node(
                    new FieldFact(
                            "schema",
                            "orders",
                            "status",
                            Optional.of(TypeFamily.TEXT),
                            false,
                            new Span("db/V1__orders.sql", 3, 3))
                        .node())
                .textField(
                    "entity",
                    "orders",
                    "status",
                    true,
                    new Span("src/Order.java", 8, 8),
                    "open",
                    "paid")
                .specifies(
                    "orders#requirement:status",
                    new Span("specs/orders/spec.md", 2, 2),
                    "#field:schema:orders.status",
                    "orders.status")
                .specifies(
                    "orders#requirement:status",
                    new Span("specs/orders/spec.md", 2, 2),
                    "#field:entity:orders.status",
                    "orders.status")
                .specifies(
                    "orders#requirement:status",
                    new Span("specs/orders/spec.md", 2, 2),
                    "#field:api:orders.status",
                    "orders.status")
                .build(),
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
            new TestLayerBuilder()
                .textField(
                    "schema",
                    "orders",
                    "status",
                    false,
                    new Span("db/V1__orders.sql", 3, 3),
                    "open",
                    "paid",
                    "refunded")
                .textField(
                    "entity",
                    "orders",
                    "status",
                    true,
                    new Span("src/Order.java", 8, 8),
                    "open",
                    "paid")
                .specifies(
                    "orders#requirement:status",
                    new Span("specs/orders/spec.md", 2, 2),
                    "#field:schema:orders.status",
                    "orders.status")
                .specifies(
                    "orders#requirement:status",
                    new Span("specs/orders/spec.md", 2, 2),
                    "#field:entity:orders.status",
                    "orders.status")
                .build(),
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

  @Test
  void fieldTheRequirementMentionsWithoutSpecifyingIsNotCompared() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestLayerBuilder()
                .textField(
                    "api",
                    "order",
                    "status",
                    true,
                    new Span("api/openapi.yaml", 12, 12),
                    "open",
                    "paid")
                .edge(
                    new Edge(
                        new CanonicalId("orders#requirement:status"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#field:api:order.status"),
                        new Span("specs/orders/spec.md", 2, 2),
                        "Order.status",
                        "Order.status"))
                .build(),
            Set.of(),
            Set.of(NodeKind.FIELD),
            Map.of(),
            Map.of(
                "specs/orders/spec.md",
                "# orders\nAn `Order.status` is one of `open`, `paid`, `closed`.\n"));

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void theGateIsNamedEnums() {
    assertThat(gate.id()).isEqualTo("enums");
  }

  @Test
  void statusTheFrontEndLacksIsReportedNamingBothMounts() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestLayerBuilder()
                .repository("api")
                .repository("web")
                .textField(
                    "jpa",
                    "order",
                    "status",
                    false,
                    new Span("api/src/Order.java", 8, 8),
                    "open",
                    "paid",
                    "closed")
                .textField(
                    "angular",
                    "order",
                    "status",
                    false,
                    new Span("web/src/order.ts", 4, 4),
                    "open",
                    "paid")
                .build(),
            Set.of(),
            Set.of(NodeKind.FIELD),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "enums",
                "web/src/order.ts",
                4,
                "values of `order.status` in mount `web`, `web/src/order.ts` differ from mount"
                    + " `api`, `api/src/Order.java`: `closed` missing"));
  }
}
