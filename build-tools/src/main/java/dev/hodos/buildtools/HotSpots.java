package dev.hodos.buildtools;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.InstantSource;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public final class HotSpots {

  private static final String MAIN = "/src/main/java/";
  private static final Duration WINDOW = Duration.ofDays(30);
  private static final int SHOWN = 10;
  private static final Comparator<Map.Entry<String, Integer>> MOST_FIRST =
      Map.Entry.<String, Integer>comparingByValue()
          .reversed()
          .thenComparing(Map.Entry.comparingByKey());

  private final List<Commit> fixes;
  private final Path root;
  private final InstantSource clock;

  HotSpots(String log, Path root, InstantSource clock) {
    this.fixes =
        Commit.log(log).stream().filter(commit -> !commit.values("Class").isEmpty()).toList();
    this.root = root;
    this.clock = clock;
  }

  public static void main(String[] args) throws IOException {
    HotSpots spots =
        new HotSpots(Files.readString(Path.of(args[1])), Path.of(args[0]), InstantSource.system());
    spots.ranking().forEach(System.out::println);
    boolean shallow = Boolean.parseBoolean(Files.readString(Path.of(args[3])).strip());
    List<String> findings = spots.judge(Integer.parseInt(args[2]), shallow);
    if (!findings.isEmpty()) {
      throw new IllegalStateException("hot spots:\n  " + String.join("\n  ", findings));
    }
  }

  List<String> ranking() {
    return counts().entrySet().stream()
        .sorted(MOST_FIRST)
        .limit(SHOWN)
        .map(entry ->
            "%s: %d fix commits in 30 days, %d lines"
                .formatted(entry.getKey(), entry.getValue(), lines(entry.getKey())))
        .toList();
  }

  List<String> judge(int maximum, boolean shallow) {
    if (shallow) {
      return List.of(
          "the checkout is shallow: the history of the last 30 days is missing;"
              + " fetch it with `git fetch --unshallow`");
    }
    Optional<Map.Entry<String, Integer>> top = counts().entrySet().stream().min(MOST_FIRST);
    int count = top.map(Map.Entry::getValue).orElse(0);
    String name = top.map(Map.Entry::getKey).orElse("no class");
    if (count > maximum) {
      return List.of(
          "%s has %d fix commits in 30 days, above `hotSpots.max` %d: fix its design"
              .formatted(name, count, maximum));
    }
    return count < maximum
        ? List.of(
            "the top count is %d (%s), below `hotSpots.max` %d: lower it in gradle.properties"
                .formatted(count, name, maximum))
        : List.of();
  }

  private Map<String, Integer> counts() {
    Map<String, Integer> counts = new TreeMap<>();
    fixes.stream()
        .filter(fix -> fix.date().isAfter(clock.instant().minus(WINDOW)))
        .forEach(fix ->
            fix.files().stream()
                .filter(file -> file.contains(MAIN) && file.endsWith(".java"))
                .map(HotSpots::className)
                .distinct()
                .forEach(name -> counts.merge(name, 1, Integer::sum)));
    return counts;
  }

  private static String className(String file) {
    return file.substring(file.lastIndexOf('/') + 1, file.length() - ".java".length());
  }

  private long lines(String name) {
    return fixes.stream()
        .flatMap(fix -> fix.files().stream())
        .filter(file -> file.contains(MAIN) && file.endsWith("/" + name + ".java"))
        .distinct()
        .mapToLong(this::length)
        .max()
        .orElse(0);
  }

  private long length(String file) {
    try {
      return Files.exists(root.resolve(file)) ? Files.readAllLines(root.resolve(file)).size() : 0;
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
