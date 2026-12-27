package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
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
            new TestLayerBuilder()
                .node(
                    new Node(
                        new CanonicalId("#operation:GET /orders"),
                        NodeKind.OPERATION,
                        "api",
                        new Span("api/contract.yaml", 4, 7)))
                .node(
                    new Node(
                        new CanonicalId("#operation:DELETE /orders/{id}"),
                        NodeKind.OPERATION,
                        "api",
                        new Span("api/contract.yaml", 9, 12)))
                .node("orders#requirement:list", NodeKind.REQUIREMENT)
                .specifies(
                    "orders#requirement:list",
                    new Span("specs/orders/spec.md", 9, 9),
                    "#operation:GET /orders",
                    "GET /orders")
                .build(),
            Set.of(),
            Set.of(NodeKind.OPERATION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "operations",
                "api/contract.yaml",
                9,
                "operation `DELETE /orders/{id}` of `api/contract.yaml` is specified by no"
                    + " requirement"));
  }

  @Test
  void operationNamedByRequirementThatNoContractHoldsIsReportedNamingBoth() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestLayerBuilder()
                .unresolved(
                    "orders#requirement:refund",
                    new Span("specs/orders/spec.md", 14, 14),
                    "#operation:POST /refunds",
                    "POST /refunds")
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
                .unresolved(
                    "orders#requirement:refund",
                    new Span("specs/orders/spec.md", 16, 16),
                    "#field:refund.note",
                    "note")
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
            new TestLayerBuilder()
                .node("dialect/changes#change:drop-export", NodeKind.CHANGE)
                .node("orders#requirement:orders-are-exported", NodeKind.REQUIREMENT)
                .removes(
                    "dialect/changes#change:drop-export",
                    new Span("changes/drop-export/specs/orders/spec.md", 3, 3),
                    "orders#requirement:orders-are-exported",
                    "Orders are exported")
                .unresolved(
                    "orders#requirement:orders-are-exported",
                    new Span("specs/orders/spec.md", 12, 12),
                    "#operation:GET /exports",
                    "GET /exports")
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
            new TestLayerBuilder()
                .node(
                    new Node(
                        new CanonicalId("#operation:GET /orders"),
                        NodeKind.OPERATION,
                        "api",
                        new Span("api/contract.yaml", 4, 7)))
                .build(),
            Set.of());

    GateResult result = gate.run(tree);

    assertThat(gate.id()).isEqualTo("operations");
    assertThat(result.findings()).isEmpty();
    assertThat(result.notices())
        .containsExactly("no API description was read, so no operation was checked");
  }
}
