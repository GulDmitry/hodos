package dev.hodos.harness.board;

import dev.hodos.harness.verb.Context;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

// One task file of backlog/tasks, read by its section markers; the notes run to the end of the
// file, because a later append lands after the closing marker.
public final class TaskFile {

  private static final String NOTES_BEGIN = "<!-- SECTION:NOTES:BEGIN -->";
  private static final String NOTES_END = "<!-- SECTION:NOTES:END -->";

  private final Path file;

  private TaskFile(Path file) {
    this.file = file;
  }

  public static Optional<TaskFile> find(Context context, String key) {
    Path folder = context.repository().resolve("backlog/tasks");
    if (!Files.isDirectory(folder)) {
      return Optional.empty();
    }
    String prefix = key.toLowerCase(Locale.ROOT) + " - ";
    try (Stream<Path> files = Files.list(folder)) {
      return files
          .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).startsWith(prefix))
          .filter(path -> path.getFileName().toString().endsWith(".md"))
          .sorted()
          .findFirst()
          .map(TaskFile::new);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list " + folder, e);
    }
  }

  public List<String> section(String name) {
    List<String> inside = new ArrayList<>();
    boolean open = false;
    for (String line : lines()) {
      if (line.equals("<!-- SECTION:" + name + ":END -->")) {
        open = false;
      }
      if (open) {
        inside.add(line);
      }
      if (line.equals("<!-- SECTION:" + name + ":BEGIN -->")) {
        open = true;
      }
    }
    return inside;
  }

  public List<String> notes() {
    List<String> notes = new ArrayList<>();
    boolean open = false;
    for (String line : lines()) {
      if (open && !line.equals(NOTES_END)) {
        notes.add(line);
      }
      if (line.equals(NOTES_BEGIN)) {
        open = true;
      }
    }
    return notes;
  }

  public void replaceNotes(List<String> notes) {
    List<String> out = new ArrayList<>();
    for (String line : lines()) {
      out.add(line);
      if (line.equals(NOTES_BEGIN)) {
        break;
      }
    }
    out.addAll(notes);
    out.add(NOTES_END);
    write(out);
  }

  private List<String> lines() {
    try {
      return Files.readAllLines(file, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private void write(List<String> lines) {
    try {
      Files.write(file, lines, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
  }
}
