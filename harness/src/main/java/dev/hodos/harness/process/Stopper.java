package dev.hodos.harness.process;

import dev.hodos.harness.port.Machine;
import dev.hodos.harness.port.Pause;
import java.time.Duration;
import java.util.List;

// A stopped (T) process holds TERM until CONT; what still lives after the grace is killed.
public final class Stopper {

  private static final Duration GRACE = Duration.ofSeconds(10);

  private final Machine machine;
  private final Pause pause;

  public Stopper(Machine machine, Pause pause) {
    this.machine = machine;
    this.pause = pause;
  }

  public List<Long> stop(List<Long> pids) {
    if (pids.isEmpty()) {
      return pids;
    }
    pids.forEach(pid -> machine.signal(pid, "TERM"));
    pids.forEach(pid -> machine.signal(pid, "CONT"));
    pause.pause(GRACE);
    ProcessTree after = new ProcessTree(machine.processes());
    pids.stream().filter(after::alive).forEach(pid -> machine.signal(pid, "KILL"));
    return pids;
  }
}
