package dev.hodos.harness.gate;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.verb.Terminal;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

// Runs every suite in order, each under its limit, the rest even after a red.
public final class Suites {

  private static final DateTimeFormatter STAMP =
      DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'", Locale.ROOT).withZone(ZoneOffset.UTC);

  private final Context context;
  private final RedGate redGate;
  private final SuiteLimit limit;
  private Path lastLog = Path.of("");

  public Suites(Context context) {
    this.context = context;
    this.redGate = new RedGate(context);
    limit = new SuiteLimit();
  }

  public int run(String name, Path tree, List<String> suites) {
    return run(name, tree, suites, List.of());
  }

  public int run(String name, Path tree, List<String> suites, List<String> branches) {
    Path log =
        context.state().file("gate-" + STAMP.format(context.ports().clock().instant()) + ".log");
    Terminal terminal = context.terminal();
    terminal.err().println("hodos-loop: " + name + " runs now: " + String.join("; ", suites));
    terminal.err().flush();
    append(log, "");
    lastLog = log;
    List<String> red = new ArrayList<>();
    for (String suite : suites) {
      if (!passes(suite, tree, log)) {
        red.add(suite);
      }
    }
    if (red.isEmpty()) {
      remove(log);
      return 0;
    }
    redGate.report(name, red, log, branches);
    return 1;
  }

  // The log of the last run; kept on disk only when that run was red.
  Path lastLog() {
    return lastLog;
  }

  private boolean passes(String suite, Path tree, Path log) {
    Instant started = context.ports().clock().instant();
    List<String> command =
        Stream.concat(Stream.of(tree.resolve("gradlew").toString()), Stream.of(suite.split(" ")))
            .filter(each -> !each.isEmpty())
            .toList();
    Outcome outcome =
        context.ports().programs().run(new Program(command, tree, Map.of(), "", limit.stop()));
    append(log, outcome.output() + outcome.error());
    Duration took = Duration.between(started, context.ports().clock().instant());
    Terminal terminal = context.terminal();
    if (outcome.stopped()) {
      terminal
          .err()
          .println(
              "hodos-loop: ./gradlew "
                  + suite
                  + " stopped at "
                  + limit.stop().toSeconds()
                  + " s, three times its ceiling; counted red");
      terminal.err().flush();
      return false;
    }
    if (took.compareTo(limit.ceiling()) > 0) {
      terminal
          .err()
          .println(
              "hodos-loop: ./gradlew "
                  + suite
                  + " ran "
                  + took.toSeconds()
                  + " s, past its "
                  + limit.ceiling().toSeconds()
                  + " s ceiling; its result counts");
      terminal.err().flush();
    }
    return outcome.exit() == 0;
  }

  private static void append(Path log, String text) {
    try {
      Files.writeString(
          log, text, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + log, e);
    }
  }

  private static void remove(Path log) {
    try {
      Files.deleteIfExists(log);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot remove " + log, e);
    }
  }
}
