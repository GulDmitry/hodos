package dev.hodos.harness.fake;

import dev.hodos.harness.port.Repo;
import dev.hodos.harness.port.Worktree;
import java.util.List;

public record FakeRepo(String head, String branch, List<Worktree> worktrees) implements Repo {

  public FakeRepo {
    worktrees = List.copyOf(worktrees);
  }

  public FakeRepo(String head, String branch) {
    this(head, branch, List.of());
  }
}
