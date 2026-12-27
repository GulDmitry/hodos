package dev.hodos.harness.config;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

// harness/loop.properties: `gate.commit.suites.turbo` replaces the commit suites under turbo,
// `merge.suites` are what `--merge` runs after its last pick; a
// suite list is split on `;`, the session flags on spaces.
public record LoopConfig(
    String taskPrefix,
    String branch,
    List<String> endGateSuites,
    List<String> commitGateSuites,
    List<String> turboCommitGateSuites,
    List<String> mergeSuites,
    List<String> sessionFlags) {

  public LoopConfig {
    endGateSuites = List.copyOf(endGateSuites);
    commitGateSuites = List.copyOf(commitGateSuites);
    turboCommitGateSuites = List.copyOf(turboCommitGateSuites);
    mergeSuites = List.copyOf(mergeSuites);
    sessionFlags = List.copyOf(sessionFlags);
  }

  public static Optional<String> missingKey(Map<String, String> properties) {
    return Stream.of(
            "task.prefix",
            "branch",
            "gate.end.suites",
            "gate.commit.suites",
            "merge.suites",
            "session.flags")
        .filter(key -> properties.getOrDefault(key, "").isBlank())
        .findFirst();
  }

  public static LoopConfig of(Map<String, String> properties) {
    return new LoopConfig(
        properties.getOrDefault("task.prefix", "").strip(),
        properties.getOrDefault("branch", "").strip(),
        split(properties.getOrDefault("gate.end.suites", ""), ";"),
        split(properties.getOrDefault("gate.commit.suites", ""), ";"),
        split(properties.getOrDefault("gate.commit.suites.turbo", ""), ";"),
        split(properties.getOrDefault("merge.suites", ""), ";"),
        split(properties.getOrDefault("session.flags", ""), " "));
  }

  private static List<String> split(String value, String separator) {
    return Stream.of(value.split(separator, -1))
        .map(String::strip)
        .filter(each -> !each.isEmpty())
        .toList();
  }
}
