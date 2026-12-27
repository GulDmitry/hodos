package dev.hodos.core.finding;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FindingTest {

  @Test
  void advisoryFindingIsPrintedAsItsReferenceThenItsGateAndTheAdvisoryMark() {
    assertThat(new Finding("navigability", "a.md", 8, "`r` is 3 links deep", true).printed())
        .isEqualTo("a.md:8: `r` is 3 links deep [navigability, advisory]");
  }
}
