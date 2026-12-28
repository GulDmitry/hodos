package dev.hodos.core.config;

import java.util.List;

public record Proving(List<String> command, int seconds) {

  public Proving {
    command = List.copyOf(command);
  }
}
