package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class OperationsGateTest {

  private final OperationsGate gate = new OperationsGate();

  @Test
  void operationNoRequirementSpecifiesIsReportedNamingTheContractFileAndTheOperation() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("#operation:GET /orders"),
                    NodeKind.OPERATION,
                    new Span("api/openapi.yaml", 4, 7))
                .node(
                    new CanonicalId("#operation:DELETE /orders/{id}"),
                    NodeKind.OPERATION,
                    new Span("api/openapi.yaml", 9, 12))
                .node("orders#requirement:list", NodeKind.REQUIREMENT)
                .edge(
                    new Edge(
                        new CanonicalId("orders#requirement:list"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#operation:GET /orders"),
                        new Span("specs/orders/spec.md", 9, 9),
                        "GET /orders",
                        "GET /orders"))
                .build(),
            Set.of(),
            Set.of(NodeKind.OPERATION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "operations",
                "api/openapi.yaml",
                9,
                "operation `DELETE /orders/{id}` of `api/openapi.yaml` is specified by no"
                    + " requirement"));
  }

  @Test
  void operationNamedByRequirementThatNoContractHoldsIsReportedNamingBoth() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .edge(
                    new Edge(
                        new CanonicalId("orders#requirement:refund"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#operation:POST /refunds"),
                        new Span("specs/orders/spec.md", 14, 14),
                        "POST /refunds",
                        "POST /refunds",
                        false,
                        new TreeMap<>()))
                .edge(
                    new Edge(
                        new CanonicalId("orders#requirement:refund"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#operation:GET /refunds"),
                        new Span("specs/orders/spec.md", 15, 15),
                        "GET /refunds",
                        "GET /refunds",
                        false,
                        new TreeMap<>()))
                .edge(
                    new Edge(
                        new CanonicalId("orders#requirement:refund"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#field:refund.note"),
                        new Span("specs/orders/spec.md", 16, 16),
                        "note",
                        "note",
                        false,
                        new TreeMap<>()))
                .build(),
            Set.of(),
            Set.of(NodeKind.OPERATION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "operations",
                "specs/orders/spec.md",
                14,
                "operation `POST /refunds` of `orders#requirement:refund` is held by no contract"));
  }

  @Test
  void operationNamedOnlyByRequirementPendingChangeRemovesIsLeftToCheckRemoved() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node("openspec/changes#change:drop-export", NodeKind.CHANGE)
                .node("orders#requirement:orders-are-exported", NodeKind.REQUIREMENT)
                .edge(
                    new Edge(
                        new CanonicalId("openspec/changes#change:drop-export"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("orders#requirement:orders-are-exported"),
                        new Span("changes/drop-export/specs/orders/spec.md", 3, 3),
                        "Requirement: Orders are exported",
                        "Orders are exported",
                        true,
                        new TreeMap<>(Map.of(Edge.REMOVES, "true"))))
                .edge(
                    new Edge(
                        new CanonicalId("orders#requirement:orders-are-exported"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#operation:GET /exports"),
                        new Span("specs/orders/spec.md", 12, 12),
                        "GET /exports",
                        "GET /exports",
                        false,
                        new TreeMap<>()))
                .build(),
            Set.of(),
            Set.of(NodeKind.OPERATION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void treeWithNoApiDescriptionGivesOneNoticeAndNoFinding() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("#operation:GET /orders"),
                    NodeKind.OPERATION,
                    new Span("api/openapi.yaml", 4, 7))
                .build(),
            Set.of());

    GateResult result = gate.run(tree);

    assertThat(gate.id()).isEqualTo("operations");
    assertThat(result.findings()).isEmpty();
    assertThat(result.notices())
        .containsExactly("no API description was read, so no operation was checked");
  }
}
