package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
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

class RemovedGateTest {

  private final RemovedGate gate = new RemovedGate();

  @Test
  void operationRealizingRemovedRequirementAndStillInTheContractIsReportedNamingBoth() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestLayerBuilder()
                .node("dialect/changes#change:drop-export", NodeKind.CHANGE)
                .node("orders#requirement:orders-are-exported", NodeKind.REQUIREMENT)
                .node("orders#requirement:orders-are-listed", NodeKind.REQUIREMENT)
                .node(
                    new Node(
                        new CanonicalId("#operation:GET /exports"),
                        NodeKind.OPERATION,
                        "api",
                        new Span("api/contract.yaml", 4, 6)))
                .node(
                    new Node(
                        new CanonicalId("#operation:GET /orders"),
                        NodeKind.OPERATION,
                        "api",
                        new Span("api/contract.yaml", 8, 10)))
                .removes(
                    "dialect/changes#change:drop-export",
                    new Span("changes/drop-export/specs/orders/spec.md", 3, 3),
                    "orders#requirement:orders-are-exported",
                    "Orders are exported")
                .specifies(
                    "orders#requirement:orders-are-exported",
                    new Span("specs/orders/spec.md", 12, 12),
                    "#operation:GET /exports",
                    "GET /exports")
                .edge(
                    new Edge(
                        new CanonicalId("orders#requirement:orders-are-exported"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#operation:GET /orders"),
                        new Span("specs/orders/spec.md", 13, 13),
                        "GET /orders",
                        "GET /orders"))
                .specifies(
                    "orders#requirement:orders-are-listed",
                    new Span("specs/orders/spec.md", 20, 20),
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
                "removed",
                "api/contract.yaml",
                4,
                "operation `GET /exports` of `api/contract.yaml` still realizes"
                    + " `orders#requirement:orders-are-exported`, which change"
                    + " `dialect/changes#change:drop-export` removes"));
  }

  @Test
  void operationGoneWithItsRequirementReportsNothing() {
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
                .node(
                    new Node(
                        new CanonicalId("#operation:GET /orders"),
                        NodeKind.OPERATION,
                        "api",
                        new Span("api/contract.yaml", 8, 10)))
                .build(),
            Set.of(),
            Set.of(NodeKind.OPERATION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void operationOfRequirementRemovedByArchivedChangeAndSpecifiedAgainReportsNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestLayerBuilder()
                .node(
                    new Node(
                        new CanonicalId("dialect/changes#change:drop-export"),
                        NodeKind.CHANGE,
                        "spec",
                        new Span("changes/archive/drop-export/proposal.md", 1, 5),
                        new TreeMap<>(Map.of(Node.ARCHIVED, "true"))))
                .node("orders#requirement:orders-are-exported", NodeKind.REQUIREMENT)
                .node(
                    new Node(
                        new CanonicalId("#operation:GET /exports"),
                        NodeKind.OPERATION,
                        "api",
                        new Span("api/contract.yaml", 4, 6)))
                .removes(
                    "dialect/changes#change:drop-export",
                    new Span("changes/archive/drop-export/specs/orders/spec.md", 3, 3),
                    "orders#requirement:orders-are-exported",
                    "Orders are exported")
                .specifies(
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
  void operationOfTheRequirementAnotherOneMentionsReportsNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestLayerBuilder()
                .node("orders#requirement:orders-are-listed", NodeKind.REQUIREMENT)
                .node(
                    new Node(
                        new CanonicalId("#operation:GET /orders"),
                        NodeKind.OPERATION,
                        "api",
                        new Span("api/contract.yaml", 8, 10)))
                .edge(
                    new Edge(
                        new CanonicalId("orders#requirement:orders-are-paged"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("orders#requirement:orders-are-listed"),
                        new Span("specs/orders/spec.md", 30, 30),
                        "Orders are listed",
                        "Orders are listed"))
                .specifies(
                    "orders#requirement:orders-are-listed",
                    new Span("specs/orders/spec.md", 20, 20),
                    "#operation:GET /orders",
                    "GET /orders")
                .build(),
            Set.of(),
            Set.of(NodeKind.OPERATION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void theGateIsNamedRemoved() {
    assertThat(gate.id()).isEqualTo("removed");
  }
}
