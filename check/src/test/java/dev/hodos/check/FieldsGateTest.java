package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.gate.GateResult;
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
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FieldsGateTest {

  private final FieldsGate gate = new FieldsGate();

  @Test
  void fieldNeitherSchemaNorEntityHoldsIsReportedNamingTheRequirementAndTheField() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(
                List.of(
                    new FieldFact(
                            "schema",
                            "orders",
                            "id",
                            Optional.of(TypeFamily.INTEGER),
                            false,
                            new Span("db/V1__orders.sql", 2, 2))
                        .node()),
                List.of(
                    new Edge(
                        new CanonicalId("orders#requirement:notes"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#field:schema:orders.memo"),
                        new Span("specs/orders/spec.md", 9, 9),
                        "orders.memo",
                        "orders.memo",
                        false,
                        new TreeMap<>()),
                    new Edge(
                        new CanonicalId("orders#requirement:notes"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#field:entity:orders.memo"),
                        new Span("specs/orders/spec.md", 9, 9),
                        "orders.memo",
                        "orders.memo",
                        false,
                        new TreeMap<>())),
                List.of()),
            Set.of(),
            Set.of(NodeKind.FIELD),
            Map.of(),
            Map.of("specs/orders/spec.md", "\n".repeat(8) + "Each order holds `orders.memo`.\n"));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "fields",
                "specs/orders/spec.md",
                9,
                "field `orders.memo` of `orders#requirement:notes` is held by no entity and no"
                    + " schema"));
  }

  @Test
  void fieldThatMayBeEmptyInRequirementAndIsNotNullInSchemaIsReportedNamingBothNullabilities() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(
                List.of(
                    new FieldFact(
                            "schema",
                            "orders",
                            "note",
                            Optional.of(TypeFamily.TEXT),
                            false,
                            new Span("db/V1__orders.sql", 3, 3))
                        .node(),
                    new FieldFact(
                            "entity",
                            "orders",
                            "note",
                            Optional.of(TypeFamily.TEXT),
                            true,
                            new Span("src/Order.java", 12, 12))
                        .node()),
                List.of(
                    new Edge(
                        new CanonicalId("orders#requirement:notes"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#field:schema:orders.note"),
                        new Span("specs/orders/spec.md", 2, 2),
                        "orders.note",
                        "orders.note"),
                    new Edge(
                        new CanonicalId("orders#requirement:notes"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#field:entity:orders.note"),
                        new Span("specs/orders/spec.md", 2, 2),
                        "orders.note",
                        "orders.note")),
                List.of()),
            Set.of(),
            Set.of(NodeKind.FIELD),
            Map.of(),
            Map.of(
                "specs/orders/spec.md", "# orders\nThe `orders.note` of an order may be empty.\n"));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "fields",
                "specs/orders/spec.md",
                2,
                "field `orders.note` may be empty in `orders#requirement:notes` and is NOT NULL"
                    + " in `db/V1__orders.sql`"));
  }

  @Test
  void oneFieldWithTwoTypeFamiliesIsReportedNamingBothSources() {
    FakeSpecTree tree =
        new FakeSpecTree(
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
                            Optional.of(TypeFamily.TEXT),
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

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "fields",
                "specs/orders/spec.md",
                2,
                "field `orders.total` is decimal in `db/V1__orders.sql` and text in"
                    + " `src/Order.java`"));
  }

  @Test
  void requirementSayingFieldIsRequiredOverNullableColumnIsReportedNamingBothNullabilities() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(
                List.of(
                    new FieldFact(
                            "schema",
                            "orders",
                            "note",
                            Optional.empty(),
                            true,
                            new Span("db/V1__orders.sql", 3, 3))
                        .node()),
                List.of(
                    new Edge(
                        new CanonicalId("orders#requirement:notes"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#field:schema:orders.note"),
                        new Span("specs/orders/spec.md", 2, 2),
                        "orders.note",
                        "orders.note")),
                List.of()),
            Set.of(),
            Set.of(NodeKind.FIELD),
            Map.of(),
            Map.of("specs/orders/spec.md", "# orders\nThe `orders.note` is required.\n"));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "fields",
                "specs/orders/spec.md",
                2,
                "field `orders.note` is required in `orders#requirement:notes` and nullable in"
                    + " `db/V1__orders.sql`"));
  }

  @Test
  void treeWithoutSchemaOrEntitiesGivesOneNoticeAndNoFinding() {
    GateResult result =
        gate.run(
            new FakeSpecTree(
                new Graph(List.of(), List.of(), List.of()),
                Set.of(),
                Set.of(NodeKind.REQUIREMENT),
                Map.of(),
                Map.of()));

    assertThat(result.findings()).isEmpty();
    assertThat(result.notices())
        .containsExactly("no schema or entity was read, so no field was checked");
  }

  @ParameterizedTest
  @CsvSource({"MENTIONS, #field:schema:orders.memo", "SPECIFIES, #term:memo"})
  void edgeThatSpecifiesNoFieldIsNotReported(EdgeKind kind, String target) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(
                List.of(),
                List.of(
                    new Edge(
                        new CanonicalId("orders#requirement:notes"),
                        kind,
                        new CanonicalId(target),
                        new Span("specs/orders/spec.md", 1, 1),
                        "orders.memo",
                        "orders.memo")),
                List.of()),
            Set.of(),
            Set.of(NodeKind.FIELD),
            Map.of(),
            Map.of("specs/orders/spec.md", "Each order holds `orders.memo`.\n"));

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void fieldTypedInTheSchemaAndUntypedInTheEntityIsNotReported() {
    FakeSpecTree tree =
        new FakeSpecTree(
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
                            Optional.empty(),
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

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void theGateIsNamedFields() {
    assertThat(gate.id()).isEqualTo("fields");
  }
}
