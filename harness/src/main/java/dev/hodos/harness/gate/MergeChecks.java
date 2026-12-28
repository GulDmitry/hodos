package dev.hodos.harness.gate;

import dev.hodos.harness.verb.Context;
import dev.hodos.harness.verb.Terminal;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// The suites of `merge.suites`, run in order in the repository after the last pick; the first red
// stops the rest and names each failing test as `merge red: <Class> > <method>`.
final class MergeChecks {

  private static final String FAILED = " FAILED";

  private final Context context;

  MergeChecks(Context context) {
    this.context = context;
  }

  int run(List<String> branches) {
    for (String suite : context.config().mergeSuites()) {
      Suites suites = new Suites(context);
      if (suites.run("Merge checks", context.repository(), List.of(suite), branches) != 0) {
        name(suites.lastLog());
        return 1;
      }
    }
    return 0;
  }

  private void name(Path log) {
    Terminal terminal = context.terminal();
    try {
      Files.readAllLines(log, StandardCharsets.UTF_8).stream()
          .filter(line -> !line.startsWith(">") && line.contains(" > ") && line.endsWith(FAILED))
          .map(line -> line.substring(line.lastIndexOf('.', line.indexOf(" > ")) + 1))
          .map(line -> "merge red: " + line.substring(0, line.length() - FAILED.length()).strip())
          .forEach(terminal.err()::println);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + log, e);
    }
    terminal.err().flush();
  }
}
