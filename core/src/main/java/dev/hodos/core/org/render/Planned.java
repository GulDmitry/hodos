package dev.hodos.core.org.render;

import java.util.List;

/** The stores of the tree, and how many facts no context could take. */
public record Planned(List<StorePlan> stores, int unhomed) {

  public Planned {
    stores = List.copyOf(stores);
  }
}
