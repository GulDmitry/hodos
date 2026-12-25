package dev.hodos.harness.session;

import dev.hodos.harness.board.ClosedTasks;
import dev.hodos.harness.board.Closure;
import dev.hodos.harness.board.OpenTasks;
import dev.hodos.harness.verb.Loop;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

// Ends the loop: only a spent budget, or the owner, stops it; nothing it worked stays In Progress.
@Command(name = "--done", aliases = "-d")
public final class DoneVerb implements Callable<Integer> {

  private static final String VERB = "--done";
  private static final int SPENT = 4;

  private final Loop loop;

  @Option(names = {"--owner", "-o"})
  private boolean owner;

  public DoneVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    LoopSession session = new LoopSession(loop);
    Optional<Long> pid = session.livePid();
    if (pid.isEmpty()) {
      return session.refuse(VERB, "no running hodos-loop (no live local/loop/pid)", 2);
    }
    List<String> busy = session.busy();
    if (!busy.isEmpty()) {
      return session.refuse(VERB, Refusals.running(busy), 1);
    }
    if (!owner) {
      int exit = loop.budget().read().exit();
      if (exit != SPENT) {
        return session.refuse(VERB, Refusals.budgetLeft(exit), 1);
      }
    }
    Closure closure = new ClosedTasks(loop.context()).close();
    if (closure.failure().isPresent()) {
      return session.refuse(VERB, Refusals.doneOpen(closure), 1);
    }
    if (!closure.ids().isEmpty()) {
      session.tell(VERB, "closed " + String.join(",", closure.ids()) + ".");
    }
    new OpenTasks(loop.context()).reopenInProgress();
    session.stamp("done");
    return session.end(VERB, pid.get(), "the loop stops");
  }
}
