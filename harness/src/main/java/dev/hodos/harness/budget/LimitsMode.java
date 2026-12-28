package dev.hodos.harness.budget;

import java.util.Arrays;
import java.util.Optional;

public enum LimitsMode {
  REPORT(""),
  START("--start"),
  ADD("--add"),
  UNTIL("--until"),
  UNTIL_RESET("--until-reset"),
  UNTIL_REFUSED("--until-refused"),
  BUDGET("--budget"),
  BATTERY("--battery");

  private final String flag;

  LimitsMode(String flag) {
    this.flag = flag;
  }

  public static Optional<LimitsMode> flagged(String flag) {
    return Arrays.stream(values()).filter(mode -> mode.flag.equals(flag)).findFirst();
  }

  String flag() {
    return flag;
  }

  boolean numeric() {
    return this == START || this == ADD || this == UNTIL;
  }

  boolean opens() {
    return this == START || this == UNTIL || this == UNTIL_RESET || this == UNTIL_REFUSED;
  }
}
