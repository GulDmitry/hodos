package dev.hodos.core.org.render;

import dev.hodos.core.org.Store;
import java.util.List;

/** One store of the organization tree: a folder with its own index and its capabilities. */
public record StorePlan(String name, Store kind, List<Capability> capabilities) {

  public StorePlan {
    capabilities = List.copyOf(capabilities);
  }

  public String folder() {
    return kind.label() + "/" + name;
  }
}
