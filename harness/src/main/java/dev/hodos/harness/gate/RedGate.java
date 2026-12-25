package dev.hodos.harness.gate;

import dev.hodos.harness.verb.Context;
import dev.hodos.harness.verb.Terminal;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// A red gate creates no task: a defect is fixed in the task that found it, so the note joins the
// newest In Progress task, else the board's first open one.
final class RedGate {

  private final Context context;

  RedGate(Context context) {
    this.context = context;
  }

  void report(String name, List<String> red, Path log) {
    String excerpt = excerpt(read(log));
    Terminal terminal = context.terminal();
    terminal.err().println(excerpt);
    terminal.err().println("hodos-loop: gate log " + log);
    Optional<String> task = openTask();
    if (task.isEmpty()) {
      terminal.err().println("hodos-loop: the gate is red and no task is open; read " + log);
    } else {
      String suites =
          red.stream().map(suite -> "`./gradlew " + suite + "`").collect(Collectors.joining(", "));
      context
          .ports()
          .board()
          .note(
              task.get(),
              "Red "
                  + name.toLowerCase(Locale.ROOT)
                  + ": "
                  + suites
                  + "; log "
                  + context.repository().relativize(log)
                  + "\n"
                  + excerpt);
      terminal
          .err()
          .println(
              "hodos-loop: the red gate is in the notes of "
                  + task.get()
                  + ", which the next session works first.");
    }
    terminal.err().flush();
  }

  private Optional<String> openTask() {
    Pattern id = Pattern.compile("\\b" + Pattern.quote(context.config().taskPrefix()) + "-\\d+");
    return Stream.of("In Progress", "To Do")
        .map(status -> id.matcher(context.ports().board().tasks(status)))
        .filter(Matcher::find)
        .map(Matcher::group)
        .findFirst();
  }

  // Each failing test with its first cause line; with none, what Gradle says went wrong.
  private static String excerpt(String log) {
    List<String> lines = log.lines().toList();
    List<String> failures = new ArrayList<>();
    for (int i = 0; i < lines.size(); i++) {
      String line = lines.get(i);
      if (!line.startsWith(">") && line.contains(" > ") && line.endsWith(" FAILED")) {
        failures.add(line.strip());
        if (i + 1 < lines.size() && lines.get(i + 1).startsWith(" ")) {
          failures.add("  " + lines.get(i + 1).strip());
        }
      }
    }
    if (!failures.isEmpty()) {
      return String.join("\n", failures);
    }
    int wrong = lines.indexOf("* What went wrong:");
    if (wrong < 0) {
      return "no failing test named in the log";
    }
    return lines.stream()
        .skip(wrong + 1L)
        .filter(line -> !line.isBlank())
        .findFirst()
        .orElse("no failing test named in the log");
  }

  private static String read(Path log) {
    try {
      return Files.readString(log, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + log, e);
    }
  }
}
