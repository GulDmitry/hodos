package dev.hodos.adapter.profile.lint;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import tools.jackson.databind.JsonNode;

final class IgnoreLint {

  List<String> problems(JsonNode profile) {
    Set<String> files =
        profile
            .path("files")
            .valueStream()
            .map(file -> file.path("id").asString())
            .collect(Collectors.toCollection(LinkedHashSet::new));
    JsonNode ignores = profile.path("ignore");
    List<String> problems = new ArrayList<>();
    IntStream.range(0, ignores.size())
        .forEach(i -> problems.addAll(problems(ignores.path(i), "/ignore/" + i, files)));
    return problems;
  }

  private static List<String> problems(JsonNode ignore, String at, Set<String> files) {
    List<String> problems = new ArrayList<>();
    for (String key : List.of("heading", "table", "except")) {
      if (ignore.path(key).isString()) {
        problems.addAll(
            PatternPlace.ID.problems(ignore.path(key).stringValue(), at + "/" + key, List.of()));
      }
    }
    String in = ignore.path("in").asString();
    if (ignore.has("in") && !files.contains(in)) {
      problems.add(
          at + "/in: file id `" + in + "` is not declared; declared: " + String.join(", ", files));
    }
    return problems;
  }
}
