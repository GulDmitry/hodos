package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ReferencesGateTest {

  @Test
  void mentionOfIdNoNodeDeclaresNamesFileLineAndId() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("billing/rules.md")
                .diagnostic("dangling-reference", "R99", new Span("billing/rules.md", 7, 7))
                .build(),
            Set.of());

    assertThat(new ReferencesGate(Set.of()).run(tree).findings())
        .containsExactly(
            new Finding(
                "references", "billing/rules.md", 7, "reference `R99` resolves to no node"));
  }

  @Test
  void mentionSeeingTwoDeclarationsListsBoth() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("notes.md")
                .diagnostic(
                    "ambiguous-reference",
                    "D4",
                    new Span("notes.md", 3, 3),
                    new Span("billing/decisions.md", 12, 14),
                    new Span("shipping/decisions.md", 5, 9))
                .build(),
            Set.of());

    assertThat(new ReferencesGate(Set.of()).run(tree).findings())
        .containsExactly(
            new Finding(
                "references",
                "notes.md",
                3,
                "reference `D4` resolves to 2 declarations: billing/decisions.md,"
                    + " shipping/decisions.md"));
  }

  @Test
  void mentionOnTheAllowListGivesNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("billing/rules.md")
                .diagnostic("dangling-reference", "R99", new Span("billing/rules.md", 7, 7))
                .diagnostic("dangling-reference", "R98", new Span("billing/rules.md", 8, 8))
                .build(),
            Set.of());

    assertThat(new ReferencesGate(Set.of("R99")).run(tree).findings())
        .containsExactly(
            new Finding(
                "references", "billing/rules.md", 8, "reference `R98` resolves to no node"));
  }

  @Test
  void diagnosticAnotherGateOwnsGivesNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .diagnostic("duplicate-id", "a.md#r7", new Span("a.md", 3, 3))
                .build(),
            Set.of());

    assertThat(new ReferencesGate(Set.of()).run(tree).findings()).isEmpty();
  }

  @Test
  void theGateIsNamedReferences() {
    assertThat(new ReferencesGate(Set.of()).id()).isEqualTo("references");
  }

  @Test
  void whenTheGateRunsPageByPageThenItsFindingsEqualItsWholeTreeFindings() {
    FakeSpecTree tree = new TestBrokenTreeBuilder().tree();
    ReferencesGate gate = new ReferencesGate(Set.of());

    List<Finding> pageByPage =
        tree.pages().stream().flatMap(path -> gate.run(tree, path).findings().stream()).toList();

    assertThat(pageByPage).isEqualTo(gate.run(tree).findings());
    assertThat(pageByPage)
        .extracting(Finding::path, Finding::line)
        .containsExactly(tuple("b.md", 9));
  }
}
