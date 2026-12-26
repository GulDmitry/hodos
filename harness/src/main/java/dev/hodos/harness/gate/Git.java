package dev.hodos.harness.gate;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.verb.Context;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

// One git call in a folder through the programs port.
final class Git {

  private static final Duration LIMIT = Duration.ofMinutes(2);

  private final Context context;

  Git(Context context) {
    this.context = context;
  }

  Outcome in(Path folder, String... arguments) {
    List<String> command = Stream.concat(Stream.of("git"), Stream.of(arguments)).toList();
    return context.ports().programs().run(new Program(command, folder, Map.of(), "", LIMIT));
  }

  Outcome run(String... arguments) {
    return in(context.repository(), arguments);
  }

  String out(String... arguments) {
    return run(arguments).output().strip();
  }
}
