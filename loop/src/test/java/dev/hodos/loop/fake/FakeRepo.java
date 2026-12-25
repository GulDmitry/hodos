package dev.hodos.loop.fake;

import dev.hodos.loop.port.Repo;
import dev.hodos.loop.port.Worktree;
import java.util.List;

public record FakeRepo(String head, String branch, List<Worktree> worktrees) implements Repo {

  public FakeRepo {
    worktrees = List.copyOf(worktrees);
  }

  public FakeRepo(String head, String branch) {
    this(head, branch, List.of());
  }
}
