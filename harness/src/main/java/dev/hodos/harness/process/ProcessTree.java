package dev.hodos.harness.process;

import dev.hodos.harness.port.ProcessRow;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// The machine's processes as one listing, read once per question.
public record ProcessTree(List<ProcessRow> rows) {

  public ProcessTree {
    rows = List.copyOf(rows);
  }

  public boolean alive(long pid) {
    return rows.stream().anyMatch(row -> row.pid() == pid);
  }

  // The process and every process below it, parents before children.
  public List<Long> below(long pid) {
    if (!alive(pid)) {
      return List.of();
    }
    List<Long> found = new ArrayList<>(List.of(pid));
    Deque<Long> queue = new ArrayDeque<>(found);
    while (!queue.isEmpty()) {
      long parent = queue.remove();
      rows.stream()
          .filter(row -> row.parent() == parent && !found.contains(row.pid()))
          .forEach(row -> {
            found.add(row.pid());
            queue.add(row.pid());
          });
    }
    return List.copyOf(found);
  }

  // The loop's claude session: the topmost claude below the launcher, at any depth, as the
  // launcher may run its JVM in a subshell; a spawned agent has left the tree.
  public List<Long> sessions(long loopPid) {
    Set<Long> claudes = new HashSet<>();
    rows.stream()
        .filter(row -> row.command().contains("claude"))
        .forEach(row -> claudes.add(row.pid()));
    return rows.stream()
        .filter(row -> claudes.contains(row.pid()) && row.pid() != loopPid)
        .filter(row -> under(row.pid(), loopPid))
        .filter(row -> claudes.stream().noneMatch(c -> c != row.pid() && under(row.pid(), c)))
        .map(ProcessRow::pid)
        .toList();
  }

  // Whether the ancestor is the process itself or a parent of a parent; a cycle ends the walk.
  public boolean under(long pid, long ancestor) {
    Map<Long, Long> parents = new HashMap<>();
    rows.forEach(row -> parents.put(row.pid(), row.parent()));
    Set<Long> seen = new HashSet<>();
    long at = pid;
    while (at > 1 && seen.add(at)) {
      if (at == ancestor) {
        return true;
      }
      at = parents.getOrDefault(at, 0L);
    }
    return false;
  }
}
