package dev.hodos.core.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class GraphBuilderTest {

  @Test
  void twoFragmentsDefiningOneCanonicalIdGiveOneDuplicateIdDiagnosticNamingBothSources() {
    CanonicalId id = CanonicalId.slugged("specs/check", "A link reaches a file");
    Fragment first =
        new Fragment(
            List.of(
                new Node(id, NodeKind.REQUIREMENT, "spec", new Span("specs/check/spec.md", 9, 14))),
            List.of());
    Fragment second =
        new Fragment(
            List.of(
                new Node(id, NodeKind.REQUIREMENT, "spec", new Span("specs/check/spec.md", 3, 7)),
                new Node(
                    CanonicalId.slugged("specs/check", "A link reaches an anchor"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span("specs/check/spec.md", 16, 20))),
            List.of());

    Graph graph = new GraphBuilder().add(first).add(second).build();

    assertThat(graph.diagnostics())
        .containsExactly(
            new Diagnostic(
                "duplicate-id",
                "specs/check#a-link-reaches-a-file",
                List.of(
                    new Span("specs/check/spec.md", 3, 7),
                    new Span("specs/check/spec.md", 9, 14))));
    assertThat(graph.nodes())
        .extracting(Node::span)
        .containsExactly(
            new Span("specs/check/spec.md", 3, 7), new Span("specs/check/spec.md", 16, 20));
  }

  @Test
  void aRequirementMovedInsideItsFileKeepsItsCanonicalId() {
    Fragment before =
        new Fragment(
            List.of(
                new Node(
                    CanonicalId.slugged("specs/graph", "The edge kinds are closed"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span("specs/graph/spec.md", 10, 15))),
            List.of());
    Fragment after =
        new Fragment(
            List.of(
                new Node(
                    CanonicalId.slugged("specs/graph", "The edge kinds are closed"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span("specs/graph/spec.md", 30, 35))),
            List.of());

    Graph moved = new GraphBuilder().add(after).build();

    assertThat(moved.nodes().getFirst().id())
        .isEqualTo(new GraphBuilder().add(before).build().nodes().getFirst().id())
        .isEqualTo(new CanonicalId("specs/graph#the-edge-kinds-are-closed"));
  }

  @Test
  void aGraphBuiltTwiceFromTheSameFragmentsInAnotherOrderIsEqual() {
    CanonicalId requirement = CanonicalId.declared("specs/orders", "R7");
    CanonicalId scenario = CanonicalId.slugged("specs/orders", "An order is paid");
    CanonicalId decision = CanonicalId.declared("decisions", "D4");
    Fragment orders =
        new Fragment(
            List.of(
                new Node(scenario, NodeKind.SCENARIO, "spec", new Span("specs/orders.md", 12, 14)),
                new Node(
                    requirement, NodeKind.REQUIREMENT, "spec", new Span("specs/orders.md", 8, 14))),
            List.of(
                new Edge(
                    requirement, EdgeKind.MENTIONS, decision, new Span("specs/orders.md", 9, 9)),
                new Edge(
                    requirement, EdgeKind.LINKS, decision, new Span("specs/orders.md", 10, 10))));
    Fragment decisions =
        new Fragment(
            List.of(
                new Node(decision, NodeKind.DECISION, "spec", new Span("decisions/d4.md", 1, 20)),
                new Node(
                    decision, NodeKind.DECISION, "spec", new Span("decisions/d4-old.md", 1, 9))),
            List.of(
                new Edge(
                    decision, EdgeKind.GOVERNS, requirement, new Span("decisions/d4.md", 5, 5)),
                new Edge(
                    requirement, EdgeKind.MENTIONS, decision, new Span("specs/orders.md", 3, 3))));

    Graph forward = new GraphBuilder().add(orders).add(decisions).build();
    Graph backward = new GraphBuilder().add(decisions).add(orders).build();

    assertThat(forward).isEqualTo(backward);
    assertThat(forward.nodes())
        .extracting(Node::id)
        .containsExactly(decision, requirement, scenario);
  }
}
