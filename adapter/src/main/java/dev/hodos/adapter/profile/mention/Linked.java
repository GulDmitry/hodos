package dev.hodos.adapter.profile.mention;

import dev.hodos.core.graph.Fragment;
import java.util.Set;

public record Linked(Fragment facts, Set<String> fired) {

  public Linked {
    fired = Set.copyOf(fired);
  }
}
