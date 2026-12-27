package dev.hodos.buildtools;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toUnmodifiableMap;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

record Commit(String sha, Instant date, Map<String, List<String>> trailers, List<String> files) {

  static final String CASE = "Case";

  Commit {
    trailers =
        trailers.entrySet().stream()
            .collect(toUnmodifiableMap(Map.Entry::getKey, entry -> List.copyOf(entry.getValue())));
    files = List.copyOf(files);
  }

  static List<Commit> log(String text) {
    return Arrays.stream(text.split("\u001e\n?", -1))
        .filter(entry -> !entry.isEmpty())
        .map(Commit::of)
        .toList();
  }

  boolean isFix() {
    return Stream.of(CASE, "Class", "Uncaught", "Prevents").anyMatch(key -> !values(key).isEmpty());
  }

  List<String> values(String key) {
    return trailers.getOrDefault(key.toLowerCase(Locale.ROOT), List.of());
  }

  private static Commit of(String entry) {
    String[] fields = entry.split("\u001f", -1);
    return new Commit(
        fields[0],
        OffsetDateTime.parse(fields[1]).toInstant(),
        Arrays.stream(fields[2].split("\u001d", -1))
            .filter(trailer -> trailer.contains("\u001c"))
            .map(trailer -> trailer.split("\u001c", 2))
            .collect(
                groupingBy(
                    pair -> pair[0].toLowerCase(Locale.ROOT),
                    mapping(pair -> pair[1].strip(), toList()))),
        fields.length > 3 ? fields[3].lines().filter(file -> !file.isBlank()).toList() : List.of());
  }
}
