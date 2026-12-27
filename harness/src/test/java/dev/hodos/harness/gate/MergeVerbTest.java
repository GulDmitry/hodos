package dev.hodos.harness.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.host.GitRepo;
import dev.hodos.harness.host.HostPrograms;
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
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(new GitRepo(programs, repository))
                    .build());

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one", "two");

    assertThat(exit).isZero();
    assertThat(git.git("log", "--format=%s", "-3")).isEqualTo("second\nfirst\nstart");
    assertThat(git.git("worktree", "list", "--porcelain")).doesNotContain("worktrees");
    assertThat(repository.resolve("local/note.txt")).hasContent("from the tree");
    assertThat(repository.resolve("local/keep.txt")).hasContent("main");
    assertThat(loop.terminal())
        .contains("Merge compile runs now: compileJava compileTestJava -q")
        .contains(
            "merged 2 branches head="
                + git.git("rev-parse", "--short", "HEAD")
                + " compile_exit=0");
  }

  @Test
  void whenSecondBranchConflictsThenReleaseHoldsFirstCommitOnlyAndExitNamesBranchAndPaths() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository)
            .onRelease("c.txt", "base", "base c")
            .branch("one", "a.txt", "a", "first")
            .branch("two", "c.txt", "mine", "second")
            .onRelease("c.txt", "theirs", "release c");
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(new GitRepo(programs, repository))
                    .build());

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
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(new GitRepo(programs, repository))
                    .build());

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one", "nope");

    assertThat(exit).isEqualTo(1);
    assertThat(git.git("log", "--format=%s", "-1")).isEqualTo("start");
    assertThat(loop.terminal()).contains("merge stopped: nope does not exist; 0 merged");
  }

  @Test
  void
      whenOneStoppedMergeRunsAgainThenTheBranchAlreadyPickedIsSkippedAndTheConflictNamesItsPaths() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository)
            .onRelease("c.txt", "base", "base c")
            .branch("one", "a.txt", "a", "first")
            .branch("two", "c.txt", "mine", "second")
            .onRelease("c.txt", "theirs", "release c");
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(new GitRepo(programs, repository))
                    .build());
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
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(new GitRepo(programs, repository))
                    .build());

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
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(new GitRepo(programs, repository))
                    .build());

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
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(new GitRepo(programs, repository))
                    .build());

    int exit = new CommandLine(new MergeVerb(loop.build())).execute("one", "two");

    assertThat(exit).isEqualTo(1);
    assertThat(git.git("log", "--format=%s", "-3")).isEqualTo("second\nfirst\nstart");
    assertThat(loop.terminal()).contains("compile_exit=1");
  }
}
