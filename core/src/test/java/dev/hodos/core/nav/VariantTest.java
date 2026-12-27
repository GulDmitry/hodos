package dev.hodos.core.nav;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VariantTest {

  @Test
  void onlyTheCapVariantsNameCapAndEachIsWrittenInLowerCaseWithHyphens() {
    assertThat(
            Arrays.stream(Variant.values())
                .map(each -> each.label() + " " + each.cap())
                .collect(Collectors.joining(", ")))
        .isEqualTo(
            "prefixed OptionalInt.empty, described-today OptionalInt.empty, described-example"
                + " OptionalInt.empty, cap-1000 OptionalInt[1000], cap-4000 OptionalInt[4000],"
                + " tree-argument OptionalInt.empty, plain OptionalInt.empty, route-ids"
                + " OptionalInt.empty, open-many OptionalInt.empty, with-index OptionalInt.empty,"
                + " instructed OptionalInt.empty, entry-line OptionalInt.empty, ids"
                + " OptionalInt.empty,"
                + " grouped OptionalInt.empty, terms OptionalInt.empty, index-4000"
                + " OptionalInt.empty, capability-prefix OptionalInt.empty, shortlist"
                + " OptionalInt.empty, two-level OptionalInt.empty, generated OptionalInt.empty,"
                + " shortlist-expanded OptionalInt.empty, concern OptionalInt.empty, concern-rule"
                + " OptionalInt.empty");
  }

  @ParameterizedTest
  @CsvSource({
    "PLAIN, false, false, false",
    "ROUTE_IDS, true, false, false",
    "OPEN_MANY, false, true, false",
    "WITH_INDEX, false, false, true",
    "CAP_1000, true, true, true"
  })
  void plainServesNoHopSaverAndEachHopVariantServesItsOneAlone(
      Variant variant, boolean routeIds, boolean manyIds, boolean index) {
    assertThat(List.of(variant.routeIds(), variant.manyIds(), variant.index()))
        .containsExactly(routeIds, manyIds, index);
  }

  @Test
  void onlyTheVariantsThatShapeTheFlatIndexSaySo() {
    assertThat(Variant.IDS.shapesIndex()).isTrue();
    assertThat(Variant.CONCERN_RULE.shapesIndex()).isTrue();
    assertThat(Variant.PLAIN.shapesIndex()).isFalse();
  }
}
