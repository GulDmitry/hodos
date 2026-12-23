package dev.hodos.adapter.profile.mention;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RangesTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      textBlock =
          """
          R5   | 7    | R5,R6,R7
          R007 | 9    | R007,R008,R009
          R500 | 502  | R500,R501,R502
          R5   | 5    | R5
          R7   | 5    | R7,R5
          R1   | 1001 | R1,R1001
          R1   | 9223372036854775808 | R1,R9223372036854775808
          R9223372036854775807 | 9223372036854775808 | R9223372036854775807,R9223372036854775808
          R    | 5    | R
          R5   | x    | R5
          R5   |      | R5
          """)
  void rangeExpandsToEveryIdItSpansAndOnlyItsEndsWhenBackwardsOrWide(
      String first, String last, String ids) {
    assertThat(String.join(",", Ranges.expand(first, Optional.ofNullable(last)))).isEqualTo(ids);
  }
}
