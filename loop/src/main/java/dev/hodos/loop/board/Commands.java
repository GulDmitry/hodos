package dev.hodos.loop.board;

import dev.hodos.loop.port.Outcome;
import dev.hodos.loop.port.Program;
import dev.hodos.loop.verb.Context;
import java.time.Duration;
import java.util.List;
import java.util.Map;

// git and backlog in the repository, each call bounded.
final class Commands {

  private static final Duration LIMIT = Duration.ofSeconds(60);

  private final Context context;

  Commands(Context context) {
    this.context = context;
  }

  Outcome run(List<String> command) {
    return context
        .ports()
        .programs()
        .run(new Program(command, context.repository(), Map.of(), "", LIMIT));
  }
}
