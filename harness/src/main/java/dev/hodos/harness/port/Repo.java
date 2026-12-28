package dev.hodos.harness.port;

import java.nio.file.Path;
import java.util.List;

public interface Repo {
  String head();

  String branch();

  List<Worktree> worktrees();

  Outcome git(Path folder, List<String> arguments);
}
