package dev.hodos.harness.port;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public record Program(
    List<String> command,
    Path directory,
    Map<String, String> environment,
    String input,
    Duration limit) {
  public Program {
    command = List.copyOf(command);
    environment = Map.copyOf(environment);
  }
}
