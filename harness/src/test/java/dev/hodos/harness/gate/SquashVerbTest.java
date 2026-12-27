package dev.hodos.harness.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeSequencedRepo;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.host.GitRepo;
import dev.hodos.harness.host.HostPrograms;
import dev.hodos.harness.host.TestGitRepoBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class SquashVerbTest {

  @TempDir private Path repository;

  @Test
  void whenTaskCommitHasTwoFixupsThenOneCommitIsLeftPastBaseTreeIsSameAndLineSaysSo() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository)
            .onRelease("a.txt", "one", "task")
            .onRelease("b.txt", "two", "fixup! task")
            .onRelease("c.txt", "three", "fixup! task");
    String base = git.git("rev-parse", "HEAD~3");
    String tree = git.git("rev-parse", "--short=7", "HEAD^{tree}");
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(new GitRepo(programs, repository))
                    .build());

    int exit = new CommandLine(new SquashVerb(loop.build())).execute(base);

    assertThat(exit).isZero();
    assertThat(git.git("rev-list", "--count", base + "..HEAD")).isEqualTo("1");
    assertThat(git.git("rev-parse", "--short=7", "HEAD^{tree}")).isEqualTo(tree);
    assertThat(loop.terminal()).contains("squashed 2 fixups tree=" + tree + " unchanged");
  }

  @Test
  void whenRebaseConflictsThenItIsAbortedHeadIsTheHeadBeforeAndExitIsOne() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository)
            .onRelease("c.txt", "base", "base c")
            .onRelease("c.txt", "task", "task")
            .onRelease("c.txt", "other", "unrelated edit")
            .onRelease("c.txt", "fix", "fixup! task");
    String head = git.git("rev-parse", "HEAD");
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(new GitRepo(programs, repository))
                    .build());

    int exit = new CommandLine(new SquashVerb(loop.build())).execute("HEAD~3");

    assertThat(exit).isEqualTo(1);
    assertThat(git.git("rev-parse", "HEAD")).isEqualTo(head);
    assertThat(git.git("status", "--porcelain")).isEmpty();
    assertThat(repository.resolve(".git/rebase-merge")).doesNotExist();
  }

  @Test
  void whenNoBaseIsGivenAndBranchHasNoUpstreamThenExitIsTwoAndNothingRuns() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository).onRelease("a.txt", "one", "fixup! start");
    String head = git.git("rev-parse", "HEAD");
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(new GitRepo(programs, repository))
                    .build());

    int exit = new CommandLine(new SquashVerb(loop.build())).execute();

    assertThat(exit).isEqualTo(2);
    assertThat(git.git("rev-parse", "HEAD")).isEqualTo(head);
    assertThat(loop.terminal()).contains("no base given and no upstream");
  }

  @Test
  void whenTreeDiffersAfterRebaseThenHeadGoesBackToHeadBeforeAndExitIsOne() {
    FakeSequencedRepo repo =
        new FakeSequencedRepo()
            .answer("rev-parse HEAD", new Outcome(0, "aaaaaaa1\n", "", false))
            .answer(
                "rev-parse HEAD^{tree}",
                new Outcome(0, "bbbbbbb1\n", "", false),
                new Outcome(0, "ccccccc1\n", "", false));
    TestLoopBuilder loop =
        new TestLoopBuilder(repository).ports(new TestPortsBuilder().repo(repo).build());

    int exit = new CommandLine(new SquashVerb(loop.build())).execute("origin/release");

    assertThat(exit).isEqualTo(1);
    assertThat(repo.ran()).contains("reset --keep aaaaaaa1");
    assertThat(loop.terminal()).contains("tree changed bbbbbbb to ccccccc; reset");
  }
}
