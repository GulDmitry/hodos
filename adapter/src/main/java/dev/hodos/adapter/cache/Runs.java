package dev.hodos.adapter.cache;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.SortedSet;
import java.util.TreeSet;

record Runs(SortedSet<String> last, SortedSet<String> before) {

  private static final String LAST = "last";
  private static final String BEFORE = "before";

  Runs {
    last = Collections.unmodifiableSortedSet(new TreeSet<>(last));
    before = Collections.unmodifiableSortedSet(new TreeSet<>(before));
  }

  static Optional<Runs> read(Path file) {
    try {
      List<String> lines = Files.readAllLines(file);
      int split = lines.indexOf(BEFORE);
      boolean shaped =
          split > 0
              && LAST.equals(lines.getFirst())
              && lines.stream()
                  .skip(1)
                  .filter(line -> !BEFORE.equals(line))
                  .allMatch(line -> line.matches(CacheFolder.NAME));
      return shaped
          ? Optional.of(
              new Runs(
                  new TreeSet<>(lines.subList(1, split)),
                  new TreeSet<>(lines.subList(split + 1, lines.size()))))
          : Optional.empty();
    } catch (IOException _) {
      return Optional.empty();
    }
  }

  Runs after(SortedSet<String> run) {
    return last.equals(run) ? this : new Runs(run, last);
  }

  boolean names(String entry) {
    return last.contains(entry) || before.contains(entry);
  }

  String text() {
    return LAST + "\n" + lines(last) + BEFORE + "\n" + lines(before);
  }

  private static String lines(SortedSet<String> names) {
    return names.stream().map(name -> name + "\n").reduce("", String::concat);
  }
}
