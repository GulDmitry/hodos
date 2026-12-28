package dev.hodos.harness.cli;

import java.util.Map;
import picocli.CommandLine.Help.Ansi;

public final class Colour {

  private Colour() {}

  // The rule of `ColourPolicy` in `cli`: NO_COLOR beats FORCE_COLOR and CLICOLOR_FORCE, which beat
  // TERM=dumb.
  public static Ansi of(Map<String, String> environment) {
    if (set(environment, "NO_COLOR")) {
      return Ansi.OFF;
    }
    if (set(environment, "FORCE_COLOR") || set(environment, "CLICOLOR_FORCE")) {
      return Ansi.ON;
    }
    return "dumb".equals(environment.get("TERM")) ? Ansi.OFF : Ansi.AUTO;
  }

  private static boolean set(Map<String, String> environment, String key) {
    return !environment.getOrDefault(key, "").isEmpty();
  }
}
