package dev.hodos.cli;

import java.util.Map;
import picocli.CommandLine.Help;
import picocli.CommandLine.Help.Ansi;
import picocli.CommandLine.Help.ColorScheme;

record ColourPolicy(Ansi ansi) {

  static ColourPolicy of(Map<String, String> environment, ColourChoice flag) {
    return new ColourPolicy(
        switch (flag) {
          case ALWAYS -> Ansi.ON;
          case NEVER -> Ansi.OFF;
          case AUTO -> fromEnvironment(environment);
        });
  }

  ColorScheme scheme() {
    return Help.defaultColorScheme(ansi);
  }

  private static Ansi fromEnvironment(Map<String, String> environment) {
    if (named(environment, "NO_COLOR")) {
      return Ansi.OFF;
    }
    if (named(environment, "FORCE_COLOR") || named(environment, "CLICOLOR_FORCE")) {
      return Ansi.ON;
    }
    return "dumb".equals(environment.get("TERM")) ? Ansi.OFF : Ansi.AUTO;
  }

  private static boolean named(Map<String, String> environment, String key) {
    return !environment.getOrDefault(key, "").isEmpty();
  }
}
