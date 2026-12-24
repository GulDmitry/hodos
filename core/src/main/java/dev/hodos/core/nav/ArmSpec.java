package dev.hodos.core.nav;

import java.util.Optional;

public record ArmSpec(Arm arm, Optional<Variant> variant) {

  public static final String JOIN = "+";

  public static ArmSpec of(Arm arm) {
    return new ArmSpec(arm, Optional.empty());
  }

  public String label() {
    return arm.label() + variant.map(named -> JOIN + named.label()).orElse("");
  }
}
