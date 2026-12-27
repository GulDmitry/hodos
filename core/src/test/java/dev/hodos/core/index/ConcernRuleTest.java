package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ConcernRuleTest {

  private final ConcernRule rule =
      new ConcernRule(
          new ConcernVocabulary(
              List.of("pages?", "buttons?"),
              List.of("tables?"),
              List.of("java"),
              List.of("java", "ts")));

  @Test
  void requirementNamingNoUiDataOrImplementationWordIsBusiness() {
    assertThat(rule.business("A broker SHALL see the offers of one call.")).isTrue();
  }

  @Test
  void requirementNamingOneButtonOrOneCodeNameIsNotBusiness() {
    assertThat(rule.business("The page SHALL show a button.")).isFalse();
    assertThat(rule.business("`FlatIndex` SHALL cut summaries.")).isFalse();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "The page SHALL name a table.",
        "The page SHALL run java.",
        "java `FlatIndex` SHALL stay.",
        "`Main.java` SHALL stay."
      })
  void requirementMixingTwoKindsOfTechnicalWordIsNotBusiness(String requirement) {
    assertThat(rule.business(requirement)).isFalse();
  }

  @Test
  void whenRuleIsGivenNoVocabularyThenNoSectionIsClassed() {
    ConcernRule empty = new ConcernRule(ConcernVocabulary.none());

    assertThat(empty.business("The page SHALL name a table in `Main.java`.")).isTrue();
  }
}
