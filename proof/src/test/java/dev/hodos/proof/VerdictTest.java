package dev.hodos.proof;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class VerdictTest {

  @Test
  void verdictIsPrintedAsItsLowerCaseNameWithItsMeaning() {
    assertThat(Verdict.MISLINKED.label()).isEqualTo("mislinked");
    assertThat(Verdict.MISLINKED.meaning()).isEqualTo("only tests of other scenarios fail");
  }
}
