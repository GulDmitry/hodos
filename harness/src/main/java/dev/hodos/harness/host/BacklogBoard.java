package dev.hodos.harness.host;

import dev.hodos.harness.port.Board;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.port.Programs;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public final class BacklogBoard implements Board {

  private static final Duration LIMIT = Duration.ofSeconds(60);

  private final Programs programs;
  private final Path repository;

  public BacklogBoard(Programs programs, Path repository) {
    this.programs = programs;
    this.repository = repository;
  }

  @Override
  public String tasks(String status) {
    return backlog(List.of("backlog", "task", "list", "-s", status, "--plain")).output();
  }

  @Override
  public String notes(String task) {
    return backlog(List.of("backlog", "task", task, "--plain")).output();
  }

  @Override
  public void note(String task, String text) {
    backlog(List.of("backlog", "task", "edit", task, "--append-notes", text));
  }

  private Outcome backlog(List<String> command) {
    return programs.run(new Program(command, repository, Map.of(), "", LIMIT));
  }
}
