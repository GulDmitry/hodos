package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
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
            new TestGraphBuilder()
                .node("openspec/changes#change:drop-export", NodeKind.CHANGE)
                .node("orders#requirement:orders-are-exported", NodeKind.REQUIREMENT)
                .node("orders#requirement:orders-are-listed", NodeKind.REQUIREMENT)
                .node(
                    new CanonicalId("#operation:GET /exports"),
                    NodeKind.OPERATION,
                    new Span("api/openapi.yaml", 4, 6))
                .node(
                    new CanonicalId("#operation:GET /orders"),
                    NodeKind.OPERATION,
                    new Span("api/openapi.yaml", 8, 10))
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
                        "GET /exports"))
                .edge(
                    new Edge(
                        new CanonicalId("orders#requirement:orders-are-exported"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#operation:GET /orders"),
                        new Span("specs/orders/spec.md", 13, 13),
                        "GET /orders",
                        "GET /orders"))
                .edge(
                    new Edge(
                        new CanonicalId("orders#requirement:orders-are-listed"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#operation:GET /orders"),
                        new Span("specs/orders/spec.md", 20, 20),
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
                "removed",
                "api/openapi.yaml",
                4,
                "operation `GET /exports` of `api/openapi.yaml` still realizes"
                    + " `orders#requirement:orders-are-exported`, which change"
                    + " `openspec/changes#change:drop-export` removes"));
  }

  @Test
  void operationGoneWithItsRequirementReportsNothing() {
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
  void operationOfRequirementRemovedByArchivedChangeAndSpecifiedAgainReportsNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("openspec/changes#change:drop-export"),
                    NodeKind.CHANGE,
                    new Span("changes/archive/drop-export/proposal.md", 1, 5),
                    Map.of(Node.ARCHIVED, "true"))
                .node("orders#requirement:orders-are-exported", NodeKind.REQUIREMENT)
                .node(
                    new CanonicalId("#operation:GET /exports"),
                    NodeKind.OPERATION,
                    new Span("api/openapi.yaml", 4, 6))
                .edge(
                    new Edge(
                        new CanonicalId("openspec/changes#change:drop-export"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("orders#requirement:orders-are-exported"),
                        new Span("changes/archive/drop-export/specs/orders/spec.md", 3, 3),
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
                        "GET /exports"))
                .build(),
            Set.of(),
            Set.of(NodeKind.OPERATION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }
}
