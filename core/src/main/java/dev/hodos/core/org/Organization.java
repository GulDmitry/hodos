package dev.hodos.core.org;

import dev.hodos.core.graph.Graph;
import java.util.List;

public record Organization(Graph architecture, List<Mount> mounts, List<Context> contexts) {

  public Organization {
    mounts = List.copyOf(mounts);
    contexts = List.copyOf(contexts);
  }
}
