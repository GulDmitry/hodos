package dev.hodos.harness.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.host.TestGitRepoBuilder;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LandedTest {

  @TempDir private Path repository;

  @Test
  void whenOneLandedWorktreeIsLockedThenItIsUnlockedAndRemovedWithItsBranch() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository).branch("abc-1-slug", "a.txt", "a", "first");
    git.git("cherry-pick", "abc-1-slug");
    Path tree = repository.resolve(".claude/worktrees/abc-1-slug");
    git.git("worktree", "lock", tree.toString());

    List<String> blockers =
        new Landed(new TestGitLoopBuilder(repository).build().build().context())
            .sweep(List.of("abc-1-"));

    assertThat(blockers).isEmpty();
    assertThat(git.git("branch", "--list", "abc-1-*")).isEmpty();
    assertThat(tree).doesNotExist();
  }

  @Test
  void whenOneBranchHasNoWorktreeAndIsLandedThenSweepDeletesIt() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository).branch("worktree-agent-1", "a.txt", "a", "first");
    git.git("cherry-pick", "worktree-agent-1");
    git.git(
        "worktree", "remove", repository.resolve(".claude/worktrees/worktree-agent-1").toString());

    List<String> blockers =
        new Landed(new TestGitLoopBuilder(repository).build().build().context())
            .sweep(List.of("worktree-agent-"));

    assertThat(blockers).isEmpty();
    assertThat(git.git("branch", "--list", "worktree-agent-*")).isEmpty();
  }
}
