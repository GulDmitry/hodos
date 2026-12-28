package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CyclesGateTest {

  private final CyclesGate gate = new CyclesGate();

  @ParameterizedTest
  @CsvSource({"SUPERSEDES, supersedes", "DEPENDS_ON, depends-on", "GOVERNS, governs"})
  void aCycleOfOneEdgeKindIsOneFindingNamingTheKindAndEveryId(EdgeKind kind, String label) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(new CanonicalId("#decision:D3"), NodeKind.DECISION, new Span("d.md", 3, 6))
                .node(new CanonicalId("#decision:D7"), NodeKind.DECISION, new Span("d.md", 10, 14))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D7"),
                        kind,
                        new CanonicalId("#decision:D3"),
                        new Span("d.md", 12, 12),
                        "D3",
                        "D3"))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D3"),
                        kind,
                        new CanonicalId("#decision:D7"),
                        new Span("d.md", 5, 5),
                        "D7",
                        "D7"))
                .build(),
            Set.of(),
            Set.of(NodeKind.DECISION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding("cycles", "d.md", 3, "`" + label + "` edges form a cycle over `D3`, `D7`"));
  }

  @ParameterizedTest
  @CsvSource({"LINKS", "MENTIONS"})
  void linksAndMentionsFormingTheLoopAreNotReported(EdgeKind kind) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("a.md")
                .document("b.md")
                .edge(
                    new Edge(
                        new CanonicalId("a.md"),
                        kind,
                        new CanonicalId("b.md"),
                        new Span("a.md", 2, 2),
                        "b.md",
                        "b.md"))
                .edge(
                    new Edge(
                        new CanonicalId("b.md"),
                        kind,
                        new CanonicalId("a.md"),
                        new Span("b.md", 2, 2),
                        "a.md",
                        "a.md"))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void aNodePointingAtItselfIsTheCycleOfOne() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(new CanonicalId("#decision:D3"), NodeKind.DECISION, new Span("d.md", 3, 6))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D3"),
                        EdgeKind.SUPERSEDES,
                        new CanonicalId("#decision:D3"),
                        new Span("d.md", 5, 5),
                        "D3",
                        "D3"))
                .build(),
            Set.of(),
            Set.of(NodeKind.DECISION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding("cycles", "d.md", 3, "`supersedes` edges form a cycle over `D3`"));
  }

  @Test
  void twoCyclesSharingNoNodeAreTwoFindings() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(new CanonicalId("#decision:D1"), NodeKind.DECISION, new Span("d.md", 1, 2))
                .node(new CanonicalId("#decision:D2"), NodeKind.DECISION, new Span("d.md", 3, 4))
                .node(new CanonicalId("#decision:D5"), NodeKind.DECISION, new Span("d.md", 5, 6))
                .node(new CanonicalId("#decision:D6"), NodeKind.DECISION, new Span("d.md", 7, 8))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D1"),
                        EdgeKind.DEPENDS_ON,
                        new CanonicalId("#decision:D2"),
                        new Span("d.md", 1, 1),
                        "D2",
                        "D2"))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D2"),
                        EdgeKind.DEPENDS_ON,
                        new CanonicalId("#decision:D1"),
                        new Span("d.md", 3, 3),
                        "D1",
                        "D1"))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D5"),
                        EdgeKind.DEPENDS_ON,
                        new CanonicalId("#decision:D6"),
                        new Span("d.md", 5, 5),
                        "D6",
                        "D6"))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D6"),
                        EdgeKind.DEPENDS_ON,
                        new CanonicalId("#decision:D5"),
                        new Span("d.md", 7, 7),
                        "D5",
                        "D5"))
                .build(),
            Set.of(),
            Set.of(NodeKind.DECISION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings()).hasSize(2);
  }

  @Test
  void twoCyclesSharingOneNodeAreOneFindingNamingTheWholeComponent() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(new CanonicalId("#decision:A"), NodeKind.DECISION, new Span("d.md", 1, 2))
                .node(new CanonicalId("#decision:B"), NodeKind.DECISION, new Span("d.md", 3, 4))
                .node(new CanonicalId("#decision:C"), NodeKind.DECISION, new Span("d.md", 5, 6))
                .node(new CanonicalId("#decision:D"), NodeKind.DECISION, new Span("d.md", 7, 8))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:A"),
                        EdgeKind.SUPERSEDES,
                        new CanonicalId("#decision:B"),
                        new Span("d.md", 1, 1),
                        "B",
                        "B"))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:B"),
                        EdgeKind.SUPERSEDES,
                        new CanonicalId("#decision:A"),
                        new Span("d.md", 3, 3),
                        "A",
                        "A"))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:A"),
                        EdgeKind.SUPERSEDES,
                        new CanonicalId("#decision:C"),
                        new Span("d.md", 1, 1),
                        "C",
                        "C"))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:C"),
                        EdgeKind.SUPERSEDES,
                        new CanonicalId("#decision:D"),
                        new Span("d.md", 5, 5),
                        "D",
                        "D"))
                .edge(
                    new Edge(
                        new CanonicalId("#decision:D"),
                        EdgeKind.SUPERSEDES,
                        new CanonicalId("#decision:A"),
                        new Span("d.md", 7, 7),
                        "A",
                        "A"))
                .build(),
            Set.of(),
            Set.of(NodeKind.DECISION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "cycles", "d.md", 1, "`supersedes` edges form a cycle over `A`, `B`, `C`, `D`"));
  }

  @Test
  void theGateIsNamedCycles() {
    assertThat(gate.id()).isEqualTo("cycles");
  }

  @Test
  void twoContainersCallingEachOtherGiveOneAdvisoryFinding() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("#container:Shop/Api"),
                    NodeKind.CONTAINER,
                    new Span("m.json", 3, 6))
                .node(
                    new CanonicalId("#container:Shop/Web"),
                    NodeKind.CONTAINER,
                    new Span("m.json", 10, 14))
                .edge(
                    new Edge(
                        new CanonicalId("#container:Shop/Web"),
                        EdgeKind.DEPENDS_ON,
                        new CanonicalId("#container:Shop/Api"),
                        new Span("m.json", 12, 12),
                        "Api",
                        "Api"))
                .edge(
                    new Edge(
                        new CanonicalId("#container:Shop/Api"),
                        EdgeKind.DEPENDS_ON,
                        new CanonicalId("#container:Shop/Web"),
                        new Span("m.json", 5, 5),
                        "Web",
                        "Web"))
                .build(),
            Set.of(),
            Set.of(NodeKind.CONTAINER),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "cycles",
                "m.json",
                3,
                "`depends-on` edges form a cycle over `Shop/Api`, `Shop/Web`",
                true));
  }
}
