package dev.hodos.mutationscope;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

record ChangedLines(Map<String, Set<Integer>> byFile, Set<String> whole) {

  static final String WHOLE_FILE = "*";

  static ChangedLines read(Path file) {
    try {
      Map<String, Set<Integer>> byFile = new HashMap<>();
      Set<String> whole = new HashSet<>();
      for (String row : Files.readAllLines(file)) {
        int colon = row.lastIndexOf(':');
        String numbers = row.substring(colon + 1);
        if (WHOLE_FILE.equals(numbers)) {
          whole.add(row.substring(0, colon));
        } else {
          byFile.put(
              row.substring(0, colon),
              Arrays.stream(numbers.split(",")).map(Integer::valueOf).collect(Collectors.toSet()));
        }
      }
      return new ChangedLines(byFile, whole);
    } catch (IOException e) {
      throw new UncheckedIOException("cannot read " + file, e);
    }
  }

  boolean contains(String sourcePath, int line) {
    return whole.contains(sourcePath) || byFile.getOrDefault(sourcePath, Set.of()).contains(line);
  }
}
