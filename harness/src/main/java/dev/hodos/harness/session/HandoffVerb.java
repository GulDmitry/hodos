package dev.hodos.harness.session;

import dev.hodos.harness.board.ClosedTasks;
import dev.hodos.harness.board.Closure;
import dev.hodos.harness.verb.Loop;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

// Ends the session so the loop opens the next; its In Progress tasks stay In Progress.
@Command(name = "--handoff", aliases = "-H")
public final class HandoffVerb implements Callable<Integer> {

  private static final String VERB = "--handoff";

  private final Loop loop;

  @Parameters(arity = "0..1")
  private List<String> message = new ArrayList<>();

  public HandoffVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    LoopSession session = new LoopSession(loop);
    Optional<Long> pid = session.livePid();
    if (pid.isEmpty()) {
      return session.refuse(VERB, "no running hodos-loop (no live local/loop/pid)", 2);
    }
    Optional<Transcript> transcript = session.transcript();
    // A hand-off quoting the owner's message carries it on, so only a bare one waits for the
    // owner's answer.
    long wait =
        message.isEmpty()
            ? transcript
                .map(each -> each.answerWaitMinutes(loop.context().ports().clock().instant()))
                .orElse(0L)
            : 0;
    if (wait > 0) {
      return session.refuse(
          VERB, "refused, the owner may still answer the question: retry in " + wait + " min", 1);
    }
    List<String> busy = session.busy();
    if (!busy.isEmpty()) {
      return session.refuse(VERB, Refusals.running(busy), 1);
    }
    Closure closure = new ClosedTasks(loop.context()).close();
    if (closure.failure().isPresent()) {
      return session.refuse(VERB, Refusals.doneOpen(closure), 1);
    }
    if (!closure.ids().isEmpty()) {
      session.tell(VERB, "closed " + String.join(",", closure.ids()) + ".");
    }
    session.stamp("handoff");
    String pending =
        message.stream()
                .findFirst()
                .orElseGet(() -> loop.context().state().read("pending").orElse(""))
            + transcript.map(Transcript::lateMessages).orElse("");
    if (pending.isBlank()) {
      loop.context().state().remove("pending");
    } else {
      loop.context().state().write("pending", pending);
    }
    return session.end(VERB, pid.get(), "the loop opens the next one");
  }
}
