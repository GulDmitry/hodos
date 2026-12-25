package dev.hodos.harness.seam;

import java.util.List;

public interface Agents {
  // The tasks whose spawned agent still runs.
  List<String> live();

  // Each live agent and every process below it.
  List<Long> processes();

  // The live agents and their processes, stopped now; the pids.
  List<Long> stop();
}
