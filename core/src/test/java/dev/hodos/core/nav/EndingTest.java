package dev.hodos.core.nav;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EndingTest {

  @Test
  void endingIsNamedInLowerCaseWordsAsTheReportPrintsIt() {
    assertThat(Ending.MODEL_FAILURE.label()).isEqualTo("model failure");
  }
}
