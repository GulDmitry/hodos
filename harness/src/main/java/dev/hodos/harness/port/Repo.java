package dev.hodos.harness.port;

import java.util.List;

public interface Repo {
  String head();

  String branch();

  List<Worktree> worktrees();
}
