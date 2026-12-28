package dev.hodos.harness.run;

import dev.hodos.harness.gate.Landed;
import dev.hodos.harness.gate.Worktrees;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.verb.Loop;
import dev.hodos.harness.verb.Terminal;
import java.io.PrintWriter;
import java.time.Duration;
import java.util.List;
import java.util.Map;

// A stopped loop leaves nothing running: its agents, what its sessions left detached, the builds
// of the repository and its worktrees, the Gradle daemons; the worktrees are pruned and
// every landed task or agent worktree and branch goes; the rest is named as a blocker.
final class StopAll {

  private static final Duration DAEMONS = Duration.ofSeconds(60);

  private final Loop loop;

  StopAll(Loop loop) {
    this.loop = loop;
  }

  void stop() {
    Terminal terminal = loop.context().terminal();
    tell(terminal.err(), "agents", loop.agents().stop());
    tell(terminal.err(), "detached processes", loop.runningWork().stopDetached());
    tell(terminal.err(), "builds", loop.runningWork().stopRunning());
    loop.context()
        .ports()
        .programs()
        .run(
            new Program(
                List.of("./gradlew", "--stop"),
                loop.context().repository(),
                Map.of(),
                "",
                DAEMONS));
    new Worktrees(loop.context()).prune();
    for (String blocker : new Landed(loop.context()).sweepAll()) {
      terminal.err().println("hodos-loop: blocker, not removed: " + blocker);
    }
    terminal.err().println("hodos-loop: stopped caffeinate, builds and Gradle daemons.");
    terminal.err().flush();
  }

  private static void tell(PrintWriter err, String what, List<Long> pids) {
    if (!pids.isEmpty()) {
      err.println("hodos-loop: the loop left " + what + " running, stopped now: " + pids);
    }
  }
}
