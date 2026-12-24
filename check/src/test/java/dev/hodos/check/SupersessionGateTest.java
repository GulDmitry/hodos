package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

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

class SupersessionGateTest {

  private final SupersessionGate gate = new SupersessionGate();

  @Test
  void citationOfSupersededDecisionNamesRequirementAndBothDecisions() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("#decision:D3"),
                    NodeKind.DECISION,
                    new Span("decisions.md", 3, 6))
                .node(
                    new CanonicalId("#decision:D7"),
                    NodeKind.DECISION,
                    new Span("decisions.md", 10, 14))
                .node(
                    new CanonicalId("pay#requirement:settle"),
                    NodeKind.REQUIREMENT,
                    new Span("pay/spec.md", 5, 9))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D7"),
                        EdgeKind.SUPERSEDES,
                        new CanonicalId("#decision:D3"),
                        new Span("decisions.md", 12, 12),
                        "D3",
                        "D3"))
                .edge(
                    new Edge(
                        new CanonicalId("pay#requirement:settle"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#decision:D3"),
                        new Span("pay/spec.md", 7, 7),
                        "D3",
                        "D3"))
                .edge(
                    new Edge(
                        new CanonicalId("pay#requirement:settle"),
                        EdgeKind.LINKS,
                        new CanonicalId("#decision:D3"),
                        new Span("pay/spec.md", 8, 8),
                        "decisions.md#d3",
                        "D3"))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.DECISION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "supersession",
                "pay/spec.md",
                7,
                "decision `D3` cited from `pay#requirement:settle` is superseded by `D7`"));
  }

  @Test
  void datedAnswerCitingTheDecisionTakenAtItsDateGivesNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D7"),
                        EdgeKind.SUPERSEDES,
                        new CanonicalId("#decision:D3"),
                        new Span("decisions.md", 12, 12),
                        "D3",
                        "D3"))
                .edge(
                    new Edge(
                        new CanonicalId("#section:questions"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#decision:D3"),
                        new Span("questions.md", 4, 4),
                        "D3",
                        "2026-11-02 (D3)",
                        true,
                        new TreeMap<>(Map.of(Edge.DATED, "2026-11-02"))))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.DECISION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void lineCitingTheSupersededDecisionBesideItsSuccessorGivesNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D9"),
                        EdgeKind.SUPERSEDES,
                        new CanonicalId("#decision:D4"),
                        new Span("log.md", 20, 20),
                        "D4",
                        "D4"))
                .edge(
                    new Edge(
                        new CanonicalId("ship#requirement:pack"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#decision:D4"),
                        new Span("ship/spec.md", 7, 7),
                        "D4",
                        "D4"))
                .edge(
                    new Edge(
                        new CanonicalId("ship#requirement:pack"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#decision:D9"),
                        new Span("ship/spec.md", 7, 7),
                        "D9",
                        "D9"))
                .edge(
                    new Edge(
                        new CanonicalId("ship#requirement:pack"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#decision:D4"),
                        new Span("ship/spec.md", 9, 9),
                        "D4",
                        "D4"))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.DECISION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings()).extracting(Finding::line).containsExactly(9);
  }

  @Test
  void mentionInsideTheSupersedingDecisionGivesNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("#decision:D3"),
                    NodeKind.DECISION,
                    new Span("decisions.md", 3, 6))
                .node(
                    new CanonicalId("#decision:D7"),
                    NodeKind.DECISION,
                    new Span("decisions.md", 10, 14))
                .node(
                    new CanonicalId("decisions.md#why"),
                    NodeKind.SECTION,
                    new Span("decisions.md", 13, 14))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D7"),
                        EdgeKind.SUPERSEDES,
                        new CanonicalId("#decision:D3"),
                        new Span("decisions.md", 12, 12),
                        "D3",
                        "D3"))
                .edge(
                    new Edge(
                        new CanonicalId("decisions.md"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#decision:D3"),
                        new Span("decisions.md", 10, 10),
                        "D3",
                        "D3"))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D7"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#decision:D3"),
                        new Span("decisions.md", 20, 20),
                        "D3",
                        "D3"))
                .edge(
                    new Edge(
                        new CanonicalId("decisions.md#why"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#decision:D3"),
                        new Span("decisions.md", 14, 14),
                        "D3",
                        "D3"))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.DECISION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void twoDecisionsSupersedingEachOtherGiveOneFindingNamingTheCycle() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("#decision:D3"),
                    NodeKind.DECISION,
                    new Span("decisions.md", 3, 6))
                .node(
                    new CanonicalId("#decision:D7"),
                    NodeKind.DECISION,
                    new Span("decisions.md", 10, 14))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D7"),
                        EdgeKind.SUPERSEDES,
                        new CanonicalId("#decision:D3"),
                        new Span("decisions.md", 12, 12),
                        "D3",
                        "D3"))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D3"),
                        EdgeKind.SUPERSEDES,
                        new CanonicalId("#decision:D7"),
                        new Span("decisions.md", 5, 5),
                        "D7",
                        "D7"))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.DECISION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "supersession",
                "decisions.md",
                3,
                "decisions `D3`, `D7` supersede each other in a cycle"));
  }

  @Test
  void profileWithoutDecisionsGivesNothingAndSaysSoOnce() {
    FakeSpecTree tree = new FakeSpecTree(new TestGraphBuilder().build(), Set.of());

    assertThat(gate.run(tree).notices())
        .containsExactly("the profile gives no decisions, so no supersession was checked");
  }

  @Test
  void theGateIsNamedSupersession() {
    assertThat(gate.id()).isEqualTo("supersession");
  }
}
