package dev.hodos.loop.host;

import dev.hodos.loop.port.Program;
import dev.hodos.loop.port.Programs;
import dev.hodos.loop.port.Repo;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class GitRepo implements Repo {

  private static final Duration LIMIT = Duration.ofSeconds(30);

  private final Programs programs;
  private final Path repository;

  public GitRepo(Programs programs, Path repository) {
    this.programs = programs;
    this.repository = repository;
  }

  @Override
  public String head() {
    return git("rev-parse", "HEAD");
  }

  @Override
  public String branch() {
    return git("branch", "--show-current");
  }

  private String git(String... arguments) {
    List<String> command = Stream.concat(Stream.of("git"), Arrays.stream(arguments)).toList();
    return programs.run(new Program(command, repository, Map.of(), "", LIMIT)).output().strip();
  }
}
