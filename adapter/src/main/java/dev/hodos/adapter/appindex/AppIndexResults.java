package dev.hodos.adapter.appindex;

import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.TaskRun;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class AppIndexResults {

  public static final String HEADER = "case\tarm\tseed\tpassed\ttokens\tsteps";

  private static final int COLUMNS = 6;

  public List<TaskRun> read(Path file) {
    List<String> lines;
    try {
      lines = Files.readAllLines(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the results " + file, e);
    }
    if (lines.isEmpty() || !HEADER.equals(lines.getFirst())) {
      throw new CaseException(file + ": the first line is not the header `" + HEADER + "`");
    }
    List<TaskRun> runs = new ArrayList<>();
    for (int row = 1; row < lines.size(); row++) {
      if (!lines.get(row).isBlank()) {
        runs.add(run(file, row + 1, List.of(lines.get(row).split("\t", -1))));
      }
    }
    return List.copyOf(runs);
  }

  private static TaskRun run(Path file, int line, List<String> cells) {
    if (cells.size() != COLUMNS) {
      throw new CaseException(
          file + ": line " + line + " holds " + cells.size() + " columns, not " + COLUMNS);
    }
    if (!"true".equals(cells.get(3)) && !"false".equals(cells.get(3))) {
      throw new CaseException(file + ": line " + line + ": `passed` is neither true nor false");
    }
    return new TaskRun(
        cells.get(0),
        cells.get(1),
        count(file, line, "seed", cells.get(2)),
        Boolean.parseBoolean(cells.get(3)),
        count(file, line, "tokens", cells.get(4)),
        count(file, line, "steps", cells.get(5)));
  }

  private static int count(Path file, int line, String column, String cell) {
    try {
      int value = Integer.parseInt(cell);
      if (value >= 0) {
        return value;
      }
    } catch (NumberFormatException e) {
      throw new CaseException(
          file + ": line " + line + ": `" + column + "` is no whole number at or above 0", e);
    }
    throw new CaseException(
        file + ": line " + line + ": `" + column + "` is no whole number at or above 0");
  }
}
