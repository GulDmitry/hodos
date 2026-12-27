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

  @Test
  void whenScenarioNamesOtherSubjectsThenOnlyTheStatementCounts() {
    assertThat(
            new TestSplitAdviceBuilder(
                    """
                    ### Requirement: R1
                    The parser SHALL read a page.
                    #### Scenario: S
                    - **WHEN** a file is read
                    - **THEN** the writer SHALL save it and a log SHALL list it
                    """)
                .build())
        .isEmpty();
  }

  @Test
  void whenTheSecondShallClauseIsAnEmptyOneThenNothingIsRecommended() {
    assertThat(
            new TestSplitAdviceBuilder(
                    "### Requirement: R1\nA page SHALL be read. An empty one SHALL say so.\n")
                .build())
        .isEmpty();
  }

  @Test
  void whenTheSecondShallClauseIsOneMissingItsKeyThenNothingIsRecommended() {
    assertThat(
            new TestSplitAdviceBuilder(
                    "### Requirement: R1\nA record SHALL name a key."
                        + " One missing a key SHALL fail.\n")
                .build())
        .isEmpty();
  }

  @Test
  void whenTheSecondShallClauseOpensWithOtherwiseItThenNothingIsRecommended() {
    assertThat(
            new TestSplitAdviceBuilder(
                    "### Requirement: R1\nThe parser SHALL read a page. Otherwise it SHALL stop.\n")
                .build())
        .isEmpty();
  }

  @Test
  void whenTheSubjectIsListThenTheWholeListIsOneSubject() {
    List<Recommendation> advised =
        new TestSplitAdviceBuilder(
                "### Requirement: R1\nThe parser SHALL read a page."
                    + " Exit 0 and 1 SHALL be a report.\n")
            .build();

    assertThat(advised.get(0).change()).contains("`the parser`", "`exit 0 and 1`");
    assertThat(advised.get(0).change()).doesNotContain("`1`");
  }

  @Test
  void whenLeadInPrecedesTheSubjectThenOnlyTheSubjectIsNamed() {
    List<Recommendation> advised =
        new TestSplitAdviceBuilder(
                "### Requirement: R1\nIf a page is missing, the parser SHALL stop."
                    + " The writer SHALL save.\n")
            .build();

    assertThat(advised.get(0).change()).contains("`the parser`", "`the writer`");
  }
}
