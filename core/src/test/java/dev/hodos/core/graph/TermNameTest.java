package dev.hodos.core.graph;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TermNameTest {

  @ParameterizedTest
  @CsvSource({"Settlement, settlement", "API, aPI", "'', ''"})
  void termNameIsFoldedAtItsFirstLetterAlone(String written, String folded) {
    assertThat(TermName.folded(written)).isEqualTo(folded);
  }
}
