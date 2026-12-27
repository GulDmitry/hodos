package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ConcernRuleTest {

  @Test
  void requirementNamingNoUiDataOrImplementationWordIsBusiness() {
    assertThat(ConcernRule.business("A broker SHALL see the offers of one call.")).isTrue();
  }

  @Test
  void requirementNamingOneButtonOrOneCodeNameIsNotBusiness() {
    assertThat(ConcernRule.business("The page SHALL show a button.")).isFalse();
    assertThat(ConcernRule.business("`FlatIndex` SHALL cut summaries.")).isFalse();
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
    assertThat(ConcernRule.business(requirement)).isFalse();
  }
}
