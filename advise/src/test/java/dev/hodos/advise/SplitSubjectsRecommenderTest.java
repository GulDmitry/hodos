package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.advise.Recommendation;
import java.util.List;
import org.junit.jupiter.api.Test;

class SplitSubjectsRecommenderTest {

  @Test
  void whenRequirementHoldsTwoShallClausesOnDifferentSubjectsThenOneAdvisoryNamesBoth() {
    List<Recommendation> advised =
        new TestSplitAdviceBuilder(
                "### Requirement: R1\nThe parser SHALL read a page and the writer SHALL save it.\n")
            .build();

    assertThat(advised).hasSize(1);
    assertThat(advised.get(0).kind()).isEqualTo("split-subjects");
    assertThat(advised.get(0).targets()).containsExactly("a.md", "a.md#R1");
    assertThat(advised.get(0).change()).contains("`the parser`", "`the writer`");
    assertThat(advised.get(0).evidence().measured()).isFalse();
  }

  @Test
  void whenBothShallClausesShareTheSubjectThenNothingIsRecommended() {
    assertThat(
            new TestSplitAdviceBuilder(
                    """
                    ### Requirement: R1
                    The parser SHALL read a page and the parser SHALL log it.
                    """)
                .build())
        .isEmpty();
  }

  @Test
  void whenTheSecondShallClauseNamesItThenNothingIsRecommended() {
    assertThat(
            new TestSplitAdviceBuilder(
                    "### Requirement: R1\nThe parser SHALL read a page and it SHALL log it.\n")
                .build())
        .isEmpty();
  }
}
