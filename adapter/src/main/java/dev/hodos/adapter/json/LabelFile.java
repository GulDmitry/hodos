package dev.hodos.adapter.json;

import dev.hodos.core.config.ConfigurationException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class LabelFile {

  private static final String HEADER = "path\tline\tlabel";
  private static final int COLUMNS = 3;

  private final Path file;

  public LabelFile(Path file) {
    this.file = file;
  }

  public Map<String, Boolean> read() {
    List<String> lines;
    try {
      lines = Files.readAllLines(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
    if (lines.isEmpty() || !lines.getFirst().equals(HEADER)) {
      throw new ConfigurationException(
          file + ": the first line must be `path`, `line`, `label` parted by tabs");
    }
    Map<String, Boolean> labels = new HashMap<>();
    for (int at = 1; at < lines.size(); at++) {
      if (!lines.get(at).isBlank()) {
        String[] cells = lines.get(at).split("\t", -1);
        Optional<Boolean> right = cells.length == COLUMNS ? verdict(cells[2]) : Optional.empty();
        if (right.isEmpty() || !cells[1].matches("[1-9][0-9]*")) {
          throw new ConfigurationException(
              file + ":" + (at + 1) + ": a row is a path, a line and the label `right` or `wrong`");
        }
        if (labels.put(cells[0] + ":" + cells[1], right.get()) != null) {
          throw new ConfigurationException(
              file + ":" + (at + 1) + ": `" + cells[0] + ":" + cells[1] + "` is labelled twice");
        }
      }
    }
    return Map.copyOf(labels);
  }

  private static Optional<Boolean> verdict(String label) {
    if (label.equals("right")) {
      return Optional.of(true);
    }
    return label.equals("wrong") ? Optional.of(false) : Optional.empty();
  }
}
