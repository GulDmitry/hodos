package dev.hodos.core.nav;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ArmSpecTest {

  @ParameterizedTest
  @CsvSource({"ROUTE_IDS, true, tools+route-ids", "PLAIN, false, tools+plain"})
  void armWithTheVariantServesTheHopsTheVariantServesAndIsLabelledWithIt(
      Variant variant, boolean serves, String label) {
    ArmSpec spec = new ArmSpec(Arm.TOOLS, Optional.of(variant));

    assertThat(List.of(spec.serves(Variant::routeIds), spec.label()))
        .containsExactly(serves, label);
  }

  @Test
  void armWithoutTheVariantServesEveryHopAndIsLabelledByItsArmAlone() {
    ArmSpec spec = ArmSpec.of(Arm.TOOLS);

    assertThat(List.of(spec.serves(Variant::routeIds), spec.label()))
        .containsExactly(true, "tools");
  }
}
