package dev.hodos.core.nav;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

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
                + " instructed OptionalInt.empty, entry-line OptionalInt.empty");
  }
}
