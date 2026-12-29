package dev.hodos.harness.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.host.TestGitRepoBuilder;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class MergeVerbTest {

  @TempDir private Path repository;

  @Test
  void whenTwoBranchesPickCleanlyThenBothLandInOrderWorktreesGoneLocalCopiedAndOneLinePrints()
      throws Exception {
    final TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository)
            .branch("one", "a.txt", "a", "first")
            .branch("two", "b.txt", "b", "second")
            .ignored("one", "local/note.txt", "from the tree")
            .ignored("one", "local/keep.txt", "from the tree");
    Files.createDirectories(repository.resolve("local"));
    Files.writeString(repository.resolve("local/keep.txt"), "main");
    TestLoopBuilder loop = new TestGitLoopBuilder(repository).build();

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one", "two");

    assertThat(exit).isZero();
    assertThat(git.git("log", "--format=%s", "-3")).isEqualTo("second\nfirst\nstart");
    assertThat(git.git("worktree", "list", "--porcelain")).doesNotContain("worktrees");
    assertThat(repository.resolve("local/note.txt")).hasContent("from the tree");
    assertThat(repository.resolve("local/keep.txt")).hasContent("main");
    assertThat(loop.terminal())
        .contains("Merge checks runs now: compileJava compileTestJava -q")
        .contains(
            "merged 2 branches head="
                + git.git("rev-parse", "--short", "HEAD")
                + " compile_exit=0");
  }

  @Test
  void whenOneBranchIsMergedThenItsWorktreeAndItsBranchAreGone() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository).branch("one", "a.txt", "a", "first");
    TestLoopBuilder loop = new TestGitLoopBuilder(repository).build();

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one");

    assertThat(exit).isZero();
    assertThat(git.git("branch", "--list", "one")).isEmpty();
    assertThat(git.git("worktree", "list")).doesNotContain("one");
  }

  @Test
  void whenSecondBranchConflictsThenReleaseHoldsFirstCommitOnlyAndExitNamesBranchAndPaths() {
    TestGitRepoBuilder git = new TestConflictingBranchesBuilder(repository).build();
    TestLoopBuilder loop = new TestGitLoopBuilder(repository).build();

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one", "two");

    assertThat(exit).isEqualTo(1);
    assertThat(git.git("log", "--format=%s", "-3")).isEqualTo("first\nrelease c\nbase c");
    assertThat(git.git("status", "--porcelain")).isEmpty();
    assertThat(loop.terminal()).contains("merge stopped: two conflicts in c.txt; 1 merged");
  }

  @Test
  void whenOneBranchDoesNotExistThenTheExitNamesItAndNothingIsPicked() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository).branch("one", "a.txt", "a", "first");
    TestLoopBuilder loop = new TestGitLoopBuilder(repository).build();

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one", "nope");

    assertThat(exit).isEqualTo(1);
    assertThat(git.git("log", "--format=%s", "-1")).isEqualTo("start");
    assertThat(loop.terminal()).contains("merge stopped: nope does not exist; 0 merged");
  }

  @Test
  void
      whenOneStoppedMergeRunsAgainThenTheBranchAlreadyPickedIsSkippedAndTheConflictNamesItsPaths() {
    TestGitRepoBuilder git = new TestConflictingBranchesBuilder(repository).build();
    TestLoopBuilder loop = new TestGitLoopBuilder(repository).build();
    new CommandLine(new MergeVerb(loop.build())).execute("one", "two");

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one", "two");

    assertThat(exit).isEqualTo(1);
    assertThat(git.git("log", "--format=%s", "-3")).isEqualTo("first\nrelease c\nbase c");
    assertThat(loop.terminal()).contains("merge stopped: two conflicts in c.txt; 1 merged");
    assertThat(loop.terminal()).doesNotContain("one conflicts");
  }

  @Test
  void whenOnePickFailsWithoutOneConflictThenTheLineHoldsGitsOwnMessage() {
    new TestGitRepoBuilder(repository).branch("one", "a.txt", "a", "first").stage("a.txt", "dirty");
    TestLoopBuilder loop = new TestGitLoopBuilder(repository).build();

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one");

    assertThat(exit).isEqualTo(1);
    assertThat(loop.terminal())
        .contains("merge stopped: one fails: ")
        .doesNotContain("conflicts in");
  }

  @Test
  void whenOneBranchAddsOnePendingDecisionThenHeadHoldsTheNumberedFileAndTheTreeIsClean() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository)
            .onRelease("docs/decisions/0028-old.md", "d\n", "old")
            .branch("one", "docs/decisions/NNNN-x.md", "x\n", "record");
    TestLoopBuilder loop = new TestGitLoopBuilder(repository).build();

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one");

    assertThat(exit).isZero();
    assertThat(git.git("show", "--name-only", "--format=", "HEAD")).contains("0029-x.md");
    assertThat(git.git("status", "--porcelain")).isEmpty();
  }

  @Test
  void whenTheConfiguredSuiteIsRedThenBothPicksStayAndTheExitIs1() throws Exception {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository)
            .branch("one", "a.txt", "a", "first")
            .branch("two", "b.txt", "b", "second");
    Files.writeString(repository.resolve("gradlew"), "#!/bin/sh\nexit 3\n");
    TestLoopBuilder loop = new TestGitLoopBuilder(repository).build();

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one", "two");

    assertThat(exit).isEqualTo(1);
    assertThat(git.git("log", "--format=%s", "-3")).isEqualTo("second\nfirst\nstart");
    assertThat(loop.terminal()).contains("compile_exit=1");
  }

  @Test
  void whenAMergeLandsABranchAndAnAgentBranchWithNoUnlandedCommitIsLeftThenItIsDeleted() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository).branch("one", "a.txt", "a", "first");
    git.git("branch", "worktree-agent-x", "release");
    TestLoopBuilder loop = new TestGitLoopBuilder(repository).build();

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one");

    assertThat(exit).isZero();
    assertThat(git.git("branch", "--list", "worktree-agent-x")).isEmpty();
  }

  @Test
  void whenAnAgentBranchHoldsACommitNotOnTheCheckedOutBranchThenItStaysAndTheMergeNamesItKept() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository)
            .branch("one", "a.txt", "a", "first")
            .branch("worktree-agent-y", "y.txt", "y", "unlanded");
    git.git(
        "worktree",
        "remove",
        "-f",
        repository.resolve(".claude/worktrees/worktree-agent-y").toString());
    TestLoopBuilder loop = new TestGitLoopBuilder(repository).build();

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one");

    assertThat(exit).isZero();
    assertThat(git.git("branch", "--list", "worktree-agent-y")).contains("worktree-agent-y");
    assertThat(loop.terminal()).contains("kept worktree-agent-y");
  }
}
