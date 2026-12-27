package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class SplitSubjectsRecommenderTest {

  private static List<Recommendation> advised(String text) {
    TestGraphBuilder graph = new TestGraphBuilder().node("a.md", "R1", NodeKind.REQUIREMENT, 1, 3);
    return new SplitSubjectsRecommender()
        .recommend(
            new FakeSpecTree(graph.build(), Map.of(), new TreeMap<>(), Map.of("a.md", text)),
            List.of());
  }

  @Test
  void whenRequirementHoldsTwoShallClausesOnDifferentSubjectsThenOneAdvisoryNamesBoth() {
    List<Recommendation> advised =
        advised(
            "### Requirement: R1\nThe parser SHALL read a page and the writer SHALL save it.\n");

    assertThat(advised).hasSize(1);
    assertThat(advised.get(0).kind()).isEqualTo("split-subjects");
    assertThat(advised.get(0).targets()).containsExactly("a.md", "a.md#R1");
    assertThat(advised.get(0).change()).contains("`the parser`", "`the writer`");
    assertThat(advised.get(0).evidence().measured()).isFalse();
  }

  @Test
  void whenBothShallClausesShareTheSubjectThenNothingIsRecommended() {
    assertThat(
            advised(
                "### Requirement: R1\nThe parser SHALL read a page and the parser SHALL log it.\n"))
        .isEmpty();
  }

  @Test
  void whenTheSecondShallClauseNamesItThenNothingIsRecommended() {
    assertThat(advised("### Requirement: R1\nThe parser SHALL read a page and it SHALL log it.\n"))
        .isEmpty();
  }
}
