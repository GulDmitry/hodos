package dev.hodos.rules;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

// The edges the build hands over, rows `task=dependencies|finalizers` joined by `;`, each list
// joined by `,`.
final class TaskGraph {

  private final Map<String, List<String>> next = new HashMap<>();

  TaskGraph(String edges) {
    Arrays.stream(edges.split(";", -1))
        .filter(row -> !row.isEmpty())
        .forEach(row -> next.put(row.substring(0, row.indexOf('=')), targets(row)));
  }

  Set<String> reached(String... starts) {
    Set<String> seen = new TreeSet<>();
    Deque<String> toWalk = new ArrayDeque<>(Arrays.asList(starts));
    while (!toWalk.isEmpty()) {
      String task = toWalk.pop();
      if (seen.add(task)) {
        toWalk.addAll(next.getOrDefault(task, List.of()));
      }
    }
    return seen;
  }

  Set<String> reachedFromEach(List<String> modules, String task) {
    return reached(modules.stream().map(module -> module + ":" + task).toArray(String[]::new));
  }

  private static List<String> targets(String row) {
    return Arrays.stream(row.substring(row.indexOf('=') + 1).split("[|,]", -1))
        .filter(task -> !task.isEmpty())
        .toList();
  }
}
