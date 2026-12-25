package dev.hodos.harness.cli;

import java.util.Map;
import picocli.CommandLine.Help.Ansi;

public final class Colour {

  private Colour() {}

  // NO_COLOR beats FORCE_COLOR, which beats TERM=dumb; otherwise picocli decides by the terminal.
  public static Ansi of(Map<String, String> environment) {
    if (set(environment, "NO_COLOR")) {
      return Ansi.OFF;
    }
    if (set(environment, "FORCE_COLOR") && !"0".equals(environment.get("FORCE_COLOR"))) {
      return Ansi.ON;
    }
    return "dumb".equals(environment.get("TERM")) ? Ansi.OFF : Ansi.AUTO;
  }

  private static boolean set(Map<String, String> environment, String key) {
    return !environment.getOrDefault(key, "").isEmpty();
  }
}
