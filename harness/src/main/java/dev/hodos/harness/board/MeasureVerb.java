package dev.hodos.harness.board;

import dev.hodos.harness.gate.SuiteLimit;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.verb.Loop;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

// Runs each `Measure later:` line of the task that has `run:` and `page:`, in note order, and
// records its result; a line with a `Measured:` note does not run again. Exit 0 when every
// command exited 0, 1 when one did not, 2 for a key or a task file that is not there.
@Command(name = "--measure")
public final class MeasureVerb implements Callable<Integer> {

  private static final String VERB = "hodos-loop --measure: ";

  private final Loop loop;

  @Parameters(arity = "1", paramLabel = "<task>")
  private String task = "";

  public MeasureVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    Context context = loop.context();
    String key = task.toUpperCase(Locale.ROOT);
    Optional<TaskFile> file = TaskFile.find(context, key);
    if (file.isEmpty()) {
      return say(2, VERB + "no task file for " + key + " in backlog/tasks");
    }
    List<String> notes = file.get().notes();
    MeasureLines lines = new MeasureLines();
    int exit = 0;
    for (MeasureLines.Line line : lines.of(notes)) {
      exit = Math.max(exit, handled(key, notes, lines, line));
    }
    return exit;
  }

  private int handled(String key, List<String> notes, MeasureLines lines, MeasureLines.Line line) {
    if (line.runnable()) {
      return lines.measured(notes, line.what()) ? 0 : measure(key, line);
    }
    return say(0, "left for an agent: " + line.what());
  }

  private int measure(String key, MeasureLines.Line line) {
    Context context = loop.context();
    String command = line.run().orElseThrow();
    Duration limit = new SuiteLimit().stop();
    Instant start = context.ports().clock().instant();
    Outcome outcome =
        context
            .ports()
            .programs()
            .run(
                new Program(
                    List.of("sh", "-c", command), context.repository(), Map.of(), "", limit));
    Instant end = context.ports().clock().instant();
    String output = outcome.output() + outcome.error();
    log(key, line.number(), output);
    String page = line.page().orElseThrow();
    String date = end.atOffset(ZoneOffset.UTC).toLocalDate().toString();
    new MeasurementPage(context.repository())
        .write(
            page,
            new MeasurementPage.Result(
                date,
                line.what(),
                command,
                outcome.exit(),
                Duration.between(start, end).toSeconds(),
                output));
    context
        .ports()
        .board()
        .note(key, "Measured: " + line.what() + " exit=" + outcome.exit() + " page=" + page);
    say(0, "measured: " + line.what() + " exit=" + outcome.exit());
    return outcome.exit() == 0 ? 0 : 1;
  }

  private void log(String key, int number, String output) {
    Path file = loop.context().repository().resolve("local/measure/" + key + "-" + number + ".log");
    try {
      Files.createDirectories(file.getParent());
      Files.writeString(file, output);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
  }

  private int say(int exit, String text) {
    print(exit == 2 ? loop.context().terminal().err() : loop.context().terminal().out(), text);
    return exit;
  }

  private static void print(PrintWriter out, String text) {
    out.println(text);
    out.flush();
  }
}
