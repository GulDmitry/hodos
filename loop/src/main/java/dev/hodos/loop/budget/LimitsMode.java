package dev.hodos.loop.budget;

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
