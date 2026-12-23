package dev.hodos.buildtools;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public final class PitestDiff {

  private PitestDiff() {}

  public static void main(String[] args) {
    Survivors survivors =
        new Survivors(
            ChangedLines.of(read(args[0]), read(args[1]).lines().toList()), read(args[2]));
    List<String> findings =
        survivors.on(
            Arrays.stream(args)
                .skip(3)
                .filter(report -> Files.exists(Path.of(report)))
                .map(PitestDiff::read)
                .toList());
    if (!findings.isEmpty()) {
      throw new IllegalStateException(
          "mutants on changed lines no test kills:\n  " + String.join("\n  ", findings));
    }
  }

  private static String read(String file) {
    try {
      return Files.readString(Path.of(file));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
