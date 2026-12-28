package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Span;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StructureGateTest {

  private final StructureGate gate = new StructureGate();

  @Test
  void idDeclaredTwiceIsOneFindingNamingBothSpans() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .diagnostic(
                    "duplicate-id", "a.md#r7", new Span("a.md", 3, 3), new Span("a.md", 9, 9))
                .build(),
            Set.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding("structure", "a.md", 3, "id `a.md#r7` is declared 2 times: a.md, a.md"));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "unmatched-structure | Id, Owner | structure `Id, Owner` is claimed by no node rule and no"
            + " ignore rule",
        "range-owner | R12 | id `R12` is declared outside the file owning its range, 03-rules.md",
        "field-target | D3 | field value `D3` names no node of a kind its rule targets"
      })
  void diagnosticOfTheProfileIsOneFindingAtItsFirstSpan(
      String code, String subject, String message) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .diagnostic(
                    code, subject, new Span("07-notes.md", 4, 4), new Span("03-rules.md", 1, 1))
                .build(),
            Set.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(new Finding("structure", "07-notes.md", 4, message));
  }

  @Test
  void diagnosticAnotherGateOwnsGivesNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("README.md")
                .diagnostic("unfollowable-link", "a b.md", new Span("README.md", 2, 2))
                .build(),
            Set.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void theGateIsNamedStructure() {
    assertThat(gate.id()).isEqualTo("structure");
  }
}
