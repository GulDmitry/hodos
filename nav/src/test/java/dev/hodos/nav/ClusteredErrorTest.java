package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ClusteredErrorTest {

  @Test
  void threeClustersScaleTheirResidualsByThreeHalves() {
    ClusteredError error =
        ClusteredError.of(List.of(new Paired("a", 1), new Paired("b", 0), new Paired("c", -1)));

    assertThat(error.error()).hasValueCloseTo(0.5774, within(0.0001));
  }

  @ParameterizedTest
  @CsvSource({"49, true", "50, false"})
  void clustersFewerThanFiftyAreMarkedFew(int clusters, boolean few) {
    assertThat(new ClusteredError(0, OptionalDouble.empty(), 0, 0, clusters).few()).isEqualTo(few);
  }
}
