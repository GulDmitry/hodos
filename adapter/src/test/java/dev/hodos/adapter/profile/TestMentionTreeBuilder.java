package dev.hodos.adapter.profile;

import java.util.SortedMap;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

final class TestMentionTreeBuilder {

  private static final int FILES = 200;
  private static final int DECLARED_PER_FILE = 10;
  private static final int LINES_PER_FILE = 10;
  private static final int MENTIONS_PER_LINE = 5;

  private final long seed;

  TestMentionTreeBuilder(long seed) {
    this.seed = seed;
  }

  SortedMap<String, String> files() {
    SplittableRandom random = new SplittableRandom(seed);
    SortedMap<String, String> files = new TreeMap<>();
    IntStream.range(0, FILES)
        .forEach(file ->
            files.put(
                "part-%03d/rules.md".formatted(file),
                "# Part %d\n\n| Id | Rule |\n|----|------|\n%s%s"
                    .formatted(file, declared(file), mentions(random))));
    return files;
  }

  private static String declared(int file) {
    return IntStream.range(file * DECLARED_PER_FILE, (file + 1) * DECLARED_PER_FILE)
        .mapToObj("| R%d | A rule holds |\n"::formatted)
        .collect(Collectors.joining());
  }

  private static String mentions(SplittableRandom random) {
    return IntStream.range(0, LINES_PER_FILE)
        .mapToObj(_ ->
            random
                .ints(MENTIONS_PER_LINE, 0, FILES * DECLARED_PER_FILE)
                .mapToObj("R%d"::formatted)
                .collect(Collectors.joining(", ", "\nThis follows ", " in order.\n")))
        .collect(Collectors.joining());
  }
}
