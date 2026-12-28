package dev.hodos.harness.seam;

import java.util.List;

public interface RunningWork {
  // A build or test of the repository or a worktree, a spawned agent's own excepted: `pid cwd
  // command` each.
  List<String> running();

  // A test process whose parent ended, the same shape.
  List<String> orphans();

  // What the loop's sessions left detached, stopped now; the pids.
  List<Long> stopDetached();

  // What running() lists, stopped now; the pids.
  List<Long> stopRunning();
}
