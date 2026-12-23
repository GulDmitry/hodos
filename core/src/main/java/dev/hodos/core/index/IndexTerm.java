package dev.hodos.core.index;

import java.util.List;

public record IndexTerm(String name, List<String> aliases, String node) {

  public IndexTerm {
    aliases = aliases.stream().sorted().toList();
  }
}
