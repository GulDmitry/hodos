package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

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
}
