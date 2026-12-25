package dev.hodos.harness.config;

import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Stream;

// harness/loop.properties: a suite list is split on `;`, the session flags on spaces.
public record LoopConfig(
    String taskPrefix,
    String branch,
    List<String> endGateSuites,
    List<String> commitGateSuites,
    List<String> sessionFlags) {

  public LoopConfig {
    endGateSuites = List.copyOf(endGateSuites);
    commitGateSuites = List.copyOf(commitGateSuites);
    sessionFlags = List.copyOf(sessionFlags);
  }

  public static Optional<String> missingKey(Properties properties) {
    return Stream.of(
            "task.prefix", "branch", "gate.end.suites", "gate.commit.suites", "session.flags")
        .filter(key -> properties.getProperty(key, "").isBlank())
        .findFirst();
  }

  public static LoopConfig of(Properties properties) {
    return new LoopConfig(
        properties.getProperty("task.prefix").strip(),
        properties.getProperty("branch").strip(),
        split(properties.getProperty("gate.end.suites"), ";"),
        split(properties.getProperty("gate.commit.suites"), ";"),
        split(properties.getProperty("session.flags"), " "));
  }

  private static List<String> split(String value, String separator) {
    return Stream.of(value.split(separator, -1))
        .map(String::strip)
        .filter(each -> !each.isEmpty())
        .toList();
  }
}
