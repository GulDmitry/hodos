package dev.hodos.adapter.nav;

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
    if (lines.isEmpty() || !lines.getFirst().equals(HEADER)) {
      throw new CaseException(file + ": the first line is not the header `" + HEADER + "`");
    }
    List<TaskRun> runs = new ArrayList<>();
    for (int row = 1; row < lines.size(); row++) {
      if (!lines.get(row).isBlank()) {
        runs.add(run(file, row + 1, lines.get(row).split("\t", -1)));
      }
    }
    return List.copyOf(runs);
  }

  private static TaskRun run(Path file, int line, String[] cells) {
    if (cells.length != COLUMNS) {
      throw new CaseException(
          file + ": line " + line + " holds " + cells.length + " columns, not " + COLUMNS);
    }
    if (!cells[3].equals("true") && !cells[3].equals("false")) {
      throw new CaseException(file + ": line " + line + ": `passed` is neither true nor false");
    }
    return new TaskRun(
        cells[0],
        cells[1],
        count(file, line, "seed", cells[2]),
        Boolean.parseBoolean(cells[3]),
        count(file, line, "tokens", cells[4]),
        count(file, line, "steps", cells[5]));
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
