package dev.hodos.harness.host;

import dev.hodos.harness.port.Agent;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.port.Programs;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public final class ClaudeAgent implements Agent {

  private final Programs programs;
  private final Path repository;
  private final Path projects;

  public ClaudeAgent(Programs programs, Path repository, Path projects) {
    this.programs = programs;
    this.repository = repository;
    this.projects = projects;
  }

  @Override
  public int session(String sessionId, List<String> flags, String prompt) {
    List<String> command =
        Stream.of(Stream.of("claude", "--session-id", sessionId), flags.stream(), Stream.of(prompt))
            .flatMap(each -> each)
            .toList();
    return programs.attached(new Program(command, repository, Map.of(), "", Duration.ZERO));
  }

  @Override
  public long headless(Path directory, List<String> flags, String prompt, Path report) {
    List<String> command =
        Stream.of(Stream.of("claude", "-p"), flags.stream(), Stream.of(prompt))
            .flatMap(each -> each)
            .toList();
    return programs.start(new Program(command, directory, Map.of(), "", Duration.ZERO), report);
  }

  // Claude Code names a project's folder after its path, every `/` and `.` a `-`.
  @Override
  public Optional<Path> transcript(String sessionId) {
    Path file =
        projects
            .resolve(repository.toString().replaceAll("[/.]", "-"))
            .resolve(sessionId + ".jsonl");
    return Optional.of(file).filter(Files::isRegularFile);
  }
}
