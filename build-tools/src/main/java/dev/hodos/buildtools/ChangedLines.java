package dev.hodos.buildtools;

import static java.util.stream.Collectors.flatMapping;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

final class ChangedLines {

  private static final String NEW_FILE = "+++ b/";

  private final Map<String, Set<Integer>> lines;
  private final Set<String> whole;

  private ChangedLines(Map<String, Set<Integer>> lines, Set<String> whole) {
    this.lines = Map.copyOf(lines);
    this.whole = Set.copyOf(whole);
  }

  static ChangedLines of(String unifiedDiff, List<String> untracked) {
    List<Hunk> hunks = new ArrayList<>();
    String file = "";
    int bodyLeft = 0;
    for (String line : unifiedDiff.lines().toList()) {
      if (bodyLeft > 0) {
        bodyLeft -= line.startsWith("\\") ? 0 : 1;
      } else if (line.startsWith("+++ ")) {
        file = line.startsWith(NEW_FILE) ? line.substring(NEW_FILE.length()) : "";
      } else {
        Optional<Hunk> hunk = Hunk.at(file, line);
        hunk.ifPresent(hunks::add);
        bodyLeft = hunk.map(Hunk::body).orElse(0);
      }
    }
    return new ChangedLines(
        hunks.stream().collect(groupingBy(Hunk::file, flatMapping(Hunk::lines, toSet()))),
        Set.copyOf(untracked));
  }

  boolean touches(String sourceFile, int line) {
    String suffix = "/" + sourceFile;
    return whole.stream().anyMatch(path -> path.endsWith(suffix))
        || lines.entrySet().stream()
            .anyMatch(entry -> entry.getKey().endsWith(suffix) && entry.getValue().contains(line));
  }

  String rows() {
    return Stream.concat(
            lines.entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .map(entry ->
                    sourcePath(entry.getKey())
                        + ":"
                        + entry.getValue().stream()
                            .sorted()
                            .map(String::valueOf)
                            .collect(joining(","))),
            whole.stream().map(path -> sourcePath(path) + ":*"))
        .sorted()
        .map(row -> row + "\n")
        .collect(joining());
  }

  private static String sourcePath(String path) {
    return path.replaceFirst("^[^/]+/src/main/java/", "");
  }

  private record Hunk(String file, int from, int added, int removed) {

    private static final Pattern HEADER =
        Pattern.compile("^@@ -\\d+(?:,(\\d+))? \\+(\\d+)(?:,(\\d+))? @@");

    static Optional<Hunk> at(String file, String line) {
      Matcher header = HEADER.matcher(line);
      return header.find()
          ? Optional.of(
              new Hunk(
                  file,
                  Integer.parseInt(header.group(2)),
                  count(header.group(3)),
                  count(header.group(1))))
          : Optional.empty();
    }

    int body() {
      return added + removed;
    }

    Stream<Integer> lines() {
      return IntStream.range(from, from + added).boxed();
    }

    private static int count(@Nullable String group) {
      return group == null ? 1 : Integer.parseInt(group);
    }
  }
}
