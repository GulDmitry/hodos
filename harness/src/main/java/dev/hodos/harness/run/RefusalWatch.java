package dev.hodos.harness.run;

import dev.hodos.harness.budget.RefusalMark;
import dev.hodos.harness.port.Machine;
import dev.hodos.harness.process.ProcessTree;
import dev.hodos.harness.session.Transcript;
import dev.hodos.harness.verb.Context;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

// On an until-refused budget the model's refusal ends the loop: the mark keeps its text, the work
// is frozen and the session ends, so the budget's next read stops the loop.
final class RefusalWatch {

  private final Context context;
  private final Freeze freeze;

  RefusalWatch(Context context) {
    this.context = context;
    this.freeze = new Freeze(context);
  }

  // One look at the session's transcript: true once the refusal ended it.
  boolean check() {
    RefusalMark mark = new RefusalMark(context.state());
    if (!mark.awaited()) {
      return false;
    }
    Optional<String> refusal =
        context
            .state()
            .read("session")
            .flatMap(id -> context.ports().agent().transcript(id))
            .map(RefusalWatch::read)
            .flatMap(Transcript::limitRefusal);
    if (refusal.isEmpty()) {
      return false;
    }
    mark.record(refusal.get());
    freeze.freeze(refusal.get());
    Machine machine = context.ports().machine();
    new ProcessTree(machine.processes())
        .sessions(LoopPid.of(context.state()))
        .forEach(pid -> machine.signal(pid, "TERM"));
    context
        .terminal()
        .err()
        .println("hodos-loop: the model refused; the work is frozen and the session ends.");
    context.terminal().err().flush();
    return true;
  }

  private static Transcript read(Path file) {
    try {
      return Transcript.of(Files.readAllLines(file, StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
