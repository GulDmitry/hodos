package dev.hodos.adapter.profile;

import dev.hodos.core.graph.Fragment;
import java.util.Set;

record Linked(Fragment facts, Set<String> fired) {

  Linked {
    fired = Set.copyOf(fired);
  }
}
