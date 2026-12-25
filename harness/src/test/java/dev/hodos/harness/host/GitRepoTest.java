package dev.hodos.harness.host;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakePrograms;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Worktree;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class GitRepoTest {

  @Test
  void whenGitListsWorktreesThenEachHasItsPathAndBranchOneDetachedOneNone() {
    GitRepo repo =
        new GitRepo(
            new FakePrograms(
                new Outcome(
                    0,
                    """
                    worktree /r
                    HEAD 1111111
                    branch refs/heads/release

                    worktree /r/.claude/worktrees/end-gate
                    HEAD 2222222
                    detached
                    """,
                    "",
                    false)),
            Path.of("/r"));

    assertThat(repo.worktrees())
        .containsExactly(
            new Worktree(Path.of("/r"), "release"),
            new Worktree(Path.of("/r/.claude/worktrees/end-gate"), ""));
  }
}
