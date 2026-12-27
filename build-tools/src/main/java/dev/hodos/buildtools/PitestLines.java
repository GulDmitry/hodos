package dev.hodos.buildtools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PitestLines {

  private PitestLines() {}

  public static void main(String[] args) throws IOException {
    Files.writeString(
        Path.of(args[2]),
        ChangedLines.of(PitestDiff.read(args[0]), PitestDiff.read(args[1]).lines().toList())
            .rows());
  }
}
