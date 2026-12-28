package dev.hodos.harness.run;

import dev.hodos.harness.gate.Worktrees;
import dev.hodos.harness.port.Ports;
import dev.hodos.harness.run.Verdicts.Flow;
import dev.hodos.harness.run.Verdicts.Next;
import dev.hodos.harness.session.LoopPrompt;
import dev.hodos.harness.state.StateDir;
import dev.hodos.harness.verb.Loop;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Sessions back to back while the budget lasts: a hand-off opens the next, a stop or a crash ends
// the loop, the owner's Ctrl+C too.
final class SessionLoop {

  // The launcher writes it on the owner's Ctrl+C; a wait looks for it this often.
  static final String INTERRUPTED = "interrupted";
  private static final Duration SLICE = Duration.ofMinutes(1);
  private static final int OWNER_INTERRUPT = 130;

  private final Loop loop;
  private final LoopPrompt prompt;
  private final Worktrees worktrees;

  SessionLoop(Loop loop) {
    this.loop = loop;
    this.prompt = new LoopPrompt(loop.context());
    worktrees = new Worktrees(loop.context());
  }

  // True when the owner's Ctrl+C ended it.
  boolean run(String mode) {
    int sessions = 0;
    while (true) {
      if (state().read(INTERRUPTED).isPresent()) {
        return true;
      }
      Next budget = Verdicts.budget(loop.budget().read().exit(), sessions);
      say(budget.message());
      if (budget.flow() == Flow.STOP) {
        return false;
      }
      if (budget.flow() == Flow.WAIT) {
        if (waited(budget.pause())) {
          return true;
        }
        continue;
      }
      sessions++;
      Optional<Next> end = session(sessions, mode);
      if (end.isEmpty()) {
        return true;
      }
      say(end.get().message());
      if (end.get().flow() == Flow.STOP) {
        return false;
      }
    }
  }

  // Empty when the owner's Ctrl+C ended the session: claude exits 130 on it alone.
  private Optional<Next> session(int number, String mode) {
    StateDir state = state();
    final Ports ports = loop.context().ports();
    state.remove("handoff");
    say("hodos-loop: session " + number);
    worktrees.prune();
    String id = UUID.randomUUID().toString();
    state.write("session", id + "\n");
    state.write("mode", mode + "\n");
    List<String> flags = new ArrayList<>(loop.context().config().sessionFlags());
    flags.addAll(List.of("--settings", state.file("settings.json").toString()));
    final Instant began = ports.clock().instant();
    int exit = ports.agent().session(id, flags, prompt.first(mode));
    say("hodos-loop: session " + number + " ended status=" + exit);
    boolean interrupted = state.read(INTERRUPTED).isPresent();
    state.remove(INTERRUPTED);
    if (interrupted && exit == OWNER_INTERRUPT) {
      return Optional.empty();
    }
    List<Long> left = loop.runningWork().stopDetached();
    if (!left.isEmpty()) {
      say("hodos-loop: session " + number + " left running, stopped now: " + left);
    }
    return Optional.of(
        Verdicts.sessionEnd(
            state.read("done").isPresent(),
            state.read("handoff").isPresent(),
            Duration.between(began, ports.clock().instant())));
  }

  // True when the owner's Ctrl+C came during the wait.
  private boolean waited(Duration wait) {
    Duration left = wait;
    while (left.isPositive()) {
      Duration step = left.compareTo(SLICE) < 0 ? left : SLICE;
      loop.context().ports().pause().pause(step);
      left = left.minus(step);
      if (state().read(INTERRUPTED).isPresent()) {
        return true;
      }
    }
    return false;
  }

  private StateDir state() {
    return loop.context().state();
  }

  private void say(String line) {
    if (!line.isEmpty()) {
      loop.context().terminal().err().println(line);
      loop.context().terminal().err().flush();
    }
  }
}
