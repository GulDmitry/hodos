package dev.hodos.harness.board;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// One result on top of its topic page, and its row at the top of the index docs/measurements.md.
final class MeasurementPage {

  private static final int TAIL = 20;

  private final Path repository;

  MeasurementPage(Path repository) {
    this.repository = repository;
  }

  void write(String page, Result result) {
    String title = result.date() + " " + result.what();
    String name = Path.of(page).getFileName().toString().replaceFirst("\\.md$", "");
    List<String> section = section(title, result);
    Path file = repository.resolve(page);
    List<String> lines = existing(file, name);
    int at = 0;
    while (at < lines.size() && !lines.get(at).startsWith("## ")) {
      at++;
    }
    lines.addAll(at, section);
    save(file, lines);
    Path index = repository.resolve("docs/measurements.md");
    List<String> rows = existing(index, "Measurements");
    int row = rows.indexOf("|------|-------------------|------|");
    rows.add(
        row + 1,
        "| %s | [%s](measurements/%s.md#%s) | [%s](measurements/%s.md) |"
            .formatted(result.date(), result.what(), name, anchor(title), name, name));
    save(index, rows);
  }

  private List<String> section(String title, Result result) {
    List<String> out = new ArrayList<>();
    out.add("## " + title);
    out.add("");
    out.add("- Command: `" + result.command() + "`");
    out.add("- Exit: " + result.exit() + ", seconds: " + result.seconds());
    out.add("");
    out.add("```text");
    List<String> tail = result.output().lines().toList();
    out.addAll(tail.subList(Math.max(0, tail.size() - TAIL), tail.size()));
    out.add("```");
    out.add("");
    return out;
  }

  private static String anchor(String title) {
    return title.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 -]", "").replace(' ', '-');
  }

  private static List<String> existing(Path file, String heading) {
    try {
      if (!Files.exists(file)) {
        return new ArrayList<>(List.of("# Measurements: " + heading, ""));
      }
      return new ArrayList<>(Files.readAllLines(file, StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private static void save(Path file, List<String> lines) {
    try {
      Files.createDirectories(file.getParent());
      Files.write(file, lines, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
  }

  record Result(String date, String what, String command, int exit, long seconds, String output) {}
}
