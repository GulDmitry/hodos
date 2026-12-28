package dev.hodos.core.org;

import java.util.List;

/** A bounded context or a system, with the container names and module globs it holds. */
public record Context(String name, Store store, List<String> globs) {

  public Context {
    globs = List.copyOf(globs);
  }
}
