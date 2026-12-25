package dev.hodos.harness.run;

import dev.hodos.harness.gate.Worktrees;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.verb.Loop;
import java.io.PrintWriter;
import java.time.Duration;
import java.util.List;
import java.util.Map;

// A stopped loop leaves nothing running: its agents, what its sessions left detached, the builds
// of the repository and its worktrees, the Gradle daemons; the worktrees are pruned.
final class StopAll {

  private static final Duration DAEMONS = Duration.ofSeconds(60);

  private final Loop loop;

  StopAll(Loop loop) {
    this.loop = loop;
  }

  void stop() {
    PrintWriter err = loop.context().terminal().err();
    tell(err, "agents", loop.agents().stop());
    tell(err, "detached processes", loop.runningWork().stopDetached());
    tell(err, "builds", loop.runningWork().stopRunning());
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
    err.println("hodos-loop: stopped caffeinate, builds and Gradle daemons.");
    err.flush();
    new Worktrees(loop.context()).prune();
  }

  private static void tell(PrintWriter err, String what, List<Long> pids) {
    if (!pids.isEmpty()) {
      err.println("hodos-loop: the loop left " + what + " running, stopped now: " + pids);
    }
  }
}
