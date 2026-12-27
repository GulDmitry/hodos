package dev.hodos.harness.host;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.port.Programs;
import dev.hodos.harness.port.Repo;
import dev.hodos.harness.port.Worktree;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class GitRepo implements Repo {

  private static final Duration LIMIT = Duration.ofSeconds(30);
  private static final String PATH = "worktree ";
  private static final String BRANCH = "branch refs/heads/";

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

  // The porcelain listing: a `worktree <path>` line opens each block, a `branch refs/heads/<name>`
  // line names its branch.
  @Override
  public List<Worktree> worktrees() {
    List<Worktree> trees = new ArrayList<>();
    for (String line : git("worktree", "list", "--porcelain").lines().toList()) {
      if (line.startsWith(PATH)) {
        trees.add(new Worktree(Path.of(line.substring(PATH.length())), ""));
      } else if (line.startsWith(BRANCH) && !trees.isEmpty()) {
        trees.set(
            trees.size() - 1,
            new Worktree(trees.getLast().path(), line.substring(BRANCH.length())));
      }
    }
    return List.copyOf(trees);
  }

  @Override
  public Outcome git(Path folder, List<String> arguments) {
    List<String> command = new ArrayList<>();
    command.add("git");
    command.addAll(arguments);
    return programs.run(new Program(command, folder, Map.of(), "", LIMIT));
  }

  private String git(String... arguments) {
    return git(repository, List.of(arguments)).output().strip();
  }
}
