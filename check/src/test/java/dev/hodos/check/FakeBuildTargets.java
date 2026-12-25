package dev.hodos.check;

import dev.hodos.core.port.BuildTargets;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

record FakeBuildTargets(boolean holdsBuildFile, String runner, Set<String> declared)
    implements BuildTargets {

  @Override
  public List<Target> named(String line) {
    List<String> words = Arrays.asList(line.strip().split("\\s+"));
    if (words.isEmpty() || !words.getFirst().equals(runner)) {
      return List.of();
    }
    return words.stream().skip(1).map(word -> new Target(word, declared.contains(word))).toList();
  }
}
