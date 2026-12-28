package dev.hodos.adapter.profile.mention;

import dev.hodos.core.graph.Fragment;
import java.util.List;
import java.util.Set;

record Fielded(Fragment facts, List<Integer> lines, Set<String> fired) {

  Fielded {
    lines = List.copyOf(lines);
    fired = Set.copyOf(fired);
  }
}
