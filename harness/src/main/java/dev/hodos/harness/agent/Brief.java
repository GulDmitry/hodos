package dev.hodos.harness.agent;

import dev.hodos.harness.board.NotesCompaction;
import dev.hodos.harness.board.TaskFile;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// What a build agent otherwise finds by reading: the task's description, its `Decided` lines, its
// stream's plan block, the last 30 note lines and the AGENTS.md rows the stream's paths point at.
final class Brief {

  private static final int NOTE_LINES = 30;
  private static final Pattern HEADING = Pattern.compile("^Stream (\\S+?):.*");

  private final TaskFile task;
  private final Path agents;

  Brief(TaskFile task, Path agents) {
    this.task = task;
    this.agents = agents;
  }

  Optional<String> of(String key, String stream) {
    Optional<String> block = block(stream);
    if (block.isEmpty()) {
      return Optional.empty();
    }
    List<String> notes = task.notes();
    StringBuilder out = new StringBuilder("# Brief " + key + ", stream " + stream + "\n\n");
    section(out, "Description", task.section("DESCRIPTION"));
    section(out, "Decided", NotesCompaction.decided(notes));
    section(out, "Stream " + stream, List.of(block.get()));
    List<String> tail = notes.subList(Math.max(0, notes.size() - NOTE_LINES), notes.size());
    section(out, "Last " + NOTE_LINES + " note lines", tail);
    section(out, "Read first (AGENTS.md rows)", new ReadFirst(agents).rowsFor(block.get()));
    return Optional.of(out.toString());
  }

  private Optional<String> block(String stream) {
    List<String> found = new ArrayList<>();
    List<String> current = null;
    for (String line : task.section("PLAN")) {
      Matcher heading = HEADING.matcher(line);
      if (heading.matches()) {
        if (current != null) {
          found.add(String.join("\n", current));
        }
        current = heading.group(1).equals(stream) ? new ArrayList<>() : null;
      }
      if (current != null) {
        current.add(line);
      }
    }
    if (current != null) {
      found.add(String.join("\n", current));
    }
    return found.isEmpty() ? Optional.empty() : Optional.of(found.getLast().strip());
  }

  private static void section(StringBuilder out, String title, List<String> lines) {
    out.append("## ").append(title).append("\n\n");
    lines.forEach(line -> out.append(line).append('\n'));
    out.append('\n');
  }
}
