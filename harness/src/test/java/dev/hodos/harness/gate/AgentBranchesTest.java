package dev.hodos.harness.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FlushCountingWriter;
import dev.hodos.harness.host.TestGitRepoBuilder;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AgentBranchesTest {

  @TempDir private Path repository;

  @Test
  void whenAgentBranchCommitIsAlreadyOnTheCheckedOutBranchThenTheBranchIsDeleted() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository)
            .branch("worktree-agent-p", "p.txt", "p", "picked")
            .onRelease("q.txt", "q", "moved on");
    git.git(
        "worktree",
        "remove",
        "-f",
        repository.resolve(".claude/worktrees/worktree-agent-p").toString());
    git.git("cherry-pick", "worktree-agent-p");
    Context context =
        new TestContextBuilder(repository).hostPrograms().build(new FlushCountingWriter());

    new AgentBranches(context).settle();

    assertThat(git.git("branch", "--list", "worktree-agent-p")).isEmpty();
  }

  @Test
  void whenWorktreeFolderWasRemovedByHandThenItsRegistrationIsPruned() throws IOException {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository).branch("gone", "g.txt", "g", "gone");
    Files.move(repository.resolve(".claude/worktrees/gone"), repository.resolve("moved"));
    Context context =
        new TestContextBuilder(repository).hostPrograms().build(new FlushCountingWriter());

    new AgentBranches(context).settle();

    assertThat(git.git("worktree", "list", "--porcelain")).doesNotContain("worktrees/gone");
  }

  @Test
  void whenAnAgentBranchIsKeptThenTheKeptLineIsFlushed() throws IOException {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository).branch("worktree-agent-k", "k.txt", "k", "unlanded");
    git.git(
        "worktree",
        "remove",
        "-f",
        repository.resolve(".claude/worktrees/worktree-agent-k").toString());
    try (FlushCountingWriter terminal = new FlushCountingWriter()) {
      Context context = new TestContextBuilder(repository).hostPrograms().build(terminal);

      new AgentBranches(context).settle();

      assertThat(terminal.flushes()).isPositive();
    }
  }
}
