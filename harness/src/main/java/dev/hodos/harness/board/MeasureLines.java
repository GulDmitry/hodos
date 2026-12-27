package dev.hodos.harness.board;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// The `Measure later: <what> | run: <command> | page: <page>` lines of a task's notes; a line
// without `run:` and `page:` stays for an agent.
final class MeasureLines {

  private static final String MARK = "Measure later:";

  List<Line> of(List<String> notes) {
    List<Line> lines = new ArrayList<>();
    for (String note : notes) {
      String text = note.strip();
      if (text.startsWith(MARK)) {
        lines.add(parse(lines.size() + 1, text.substring(MARK.length())));
      }
    }
    return lines;
  }

  boolean measured(List<String> notes, String what) {
    return notes.stream()
        .anyMatch(note -> note.strip().startsWith("Measured: " + what + " exit=0 "));
  }

  private Line parse(int number, String text) {
    String[] parts = text.split("\\|", -1);
    Optional<String> run = Optional.empty();
    Optional<String> page = Optional.empty();
    for (int i = 1; i < parts.length; i++) {
      String part = parts[i].strip();
      if (part.startsWith("run:")) {
        run = Optional.of(part.substring("run:".length()).strip());
      } else if (part.startsWith("page:")) {
        page = Optional.of(part.substring("page:".length()).strip());
      }
    }
    return new Line(number, parts[0].strip(), run, page);
  }

  record Line(int number, String what, Optional<String> run, Optional<String> page) {
    boolean runnable() {
      return run.isPresent() && page.isPresent();
    }
  }
}
