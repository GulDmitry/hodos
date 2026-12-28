package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MarkersGateTest {

  private final MarkersGate gate = new MarkersGate(List.of("TBD", "???", "[NEEDS CLARIFICATION"));

  @ParameterizedTest
  @ValueSource(strings = {"TBD", "???", "[NEEDS CLARIFICATION"})
  void aMarkerInTheRequirementIsReportedWithItsFileLineAndNodeId(String marker) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("specs/pay.md")
                .node(
                    CanonicalId.declared("specs/pay.md", "R1"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/pay.md", 3, 8))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(
                "specs/pay.md",
                new DocumentTree(
                    "specs/pay.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(
                                new Text(
                                    "The refund limit is " + marker + " for now.",
                                    new Span("specs/pay.md", 5, 5))),
                            new Span("specs/pay.md", 5, 5))))),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "markers",
                "specs/pay.md",
                5,
                "marker `"
                    + marker
                    + "` in `"
                    + CanonicalId.declared("specs/pay.md", "R1").value()
                    + "` is unresolved"));
  }

  @Test
  void aMarkerOnTheSecondLineOfTheTextIsReportedOnceInTheInnermostNodeHoldingThatLine() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("specs/pay.md")
                .node(
                    CanonicalId.declared("specs/pay.md", "Pricing"),
                    NodeKind.SECTION,
                    new Span("specs/pay.md", 1, 9))
                .node(
                    CanonicalId.declared("specs/pay.md", "R1"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/pay.md", 6, 6))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.SECTION, NodeKind.REQUIREMENT),
            Map.of(
                "specs/pay.md",
                new DocumentTree(
                    "specs/pay.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(
                                new Text(
                                    "The refund limit\nis TBD for now.",
                                    new Span("specs/pay.md", 5, 6))),
                            new Span("specs/pay.md", 5, 6))))),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "markers",
                "specs/pay.md",
                6,
                "marker `TBD` in `"
                    + CanonicalId.declared("specs/pay.md", "R1").value()
                    + "` is unresolved"));
  }

  @Test
  void aMarkerWrittenAsCodeIsNotReported() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("docs/a.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(
                "docs/a.md",
                new DocumentTree(
                    "docs/a.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(
                                new Text("The gate reports ", new Span("docs/a.md", 2, 2)),
                                new Code("TBD", new Span("docs/a.md", 2, 2))),
                            new Span("docs/a.md", 2, 2))))),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"TBDs pile up.", "The STBD flag.", "Is it ???? or not."})
  void aWordThatOnlyHoldsTheMarkerIsNotReported(String prose) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("docs/a.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(
                "docs/a.md",
                new DocumentTree(
                    "docs/a.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(new Text(prose, new Span("docs/a.md", 2, 2))),
                            new Span("docs/a.md", 2, 2))))),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void aProfileDeclaringNoMarkerGivesOneNotice() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("docs/a.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(),
            Map.of());

    assertThat(new MarkersGate(List.of()).run(tree).notices())
        .containsExactly("the profile declares no marker, so no page was read for one");
  }

  @Test
  void theGateIsNamedMarkers() {
    assertThat(gate.id()).isEqualTo("markers");
  }
}
