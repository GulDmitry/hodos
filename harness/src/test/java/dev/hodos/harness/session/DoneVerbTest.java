package dev.hodos.harness.session;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.host.GitRepo;
import dev.hodos.harness.host.HostPrograms;
import dev.hodos.harness.host.TestGitRepoBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.ProcessRow;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class DoneVerbTest {

  @TempDir private Path repository;

  @Test
  void whenWorkStillRunsThenDoneExits1AndListsIt() throws Exception {
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .state("pid", "4242\n")
            .budget("budget STOP spent", 4)
            .running("4300 gradlew gate")
            .ports(new TestPortsBuilder().loopProcesses().build());

    int exit = new CommandLine(new DoneVerb(loop.build())).execute();

    assertThat(exit).isEqualTo(1);
    assertThat(loop.terminal()).contains("still running:\n4300 gradlew gate");
  }

  @Test
  void whenDoneRunsAndTheBudgetIsNotSpentThenExit1() throws Exception {
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .state("pid", "4242\n")
            .budget("budget 10/50", 0)
            .ports(new TestPortsBuilder().loopProcesses().build());

    int exit = new CommandLine(new DoneVerb(loop.build())).execute();

    assertThat(exit).isEqualTo(1);
    assertThat(loop.terminal()).contains("refused, the budget is not spent (budget exit 0)");
  }

  @Test
  void whenDoneOwnerRunsWithBudgetLeftThenExit0AndInProgressTasksAreSetToDo() throws Exception {
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of(
                "backlog task list --plain -s In Progress",
                new Outcome(0, "In Progress:\n  [HIGH] ABC-7 - seven\n", "", false)),
            new FakeClock(Instant.EPOCH),
            Duration.ZERO);
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .state("pid", "4242\n")
            .budget("budget 10/50", 0)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .loopProcesses(new ProcessRow(4243, 4242, "claude --session-id s-1", "", ""))
                    .build());

    int exit = new CommandLine(new DoneVerb(loop.build())).execute("--owner");

    assertThat(exit).isZero();
    assertThat(programs.ran())
        .extracting(program -> String.join(" ", program.command()))
        .contains("backlog task edit ABC-7 -s To Do", "sh -c sleep 3; kill -TERM 4243");
    assertThat(repository.resolve("local/loop/done")).exists();
  }

  @Test
  void whenDoneRunsWithOneUnlandedTaskBranchAndOneDeadLoopCopyThenItIsRefusedNamingBoth()
      throws Exception {
    Files.createDirectories(repository.resolve("local/loop/lib.9999"));
    Files.createDirectories(repository.resolve("local/loop/lib.4242"));
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository).branch("abc-1-slug", "a.txt", "a", "first");
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .state("pid", "4242\n")
            .budget("budget STOP spent", 4)
            .ports(
                new TestPortsBuilder()
                    .repo(new GitRepo(programs, repository))
                    .loopProcesses()
                    .build());

    int exit = new CommandLine(new DoneVerb(loop.build())).execute();

    assertThat(exit).isEqualTo(1);
    assertThat(loop.terminal())
        .contains("abc-1-slug", "lib.9999", "the loop would leave garbage")
        .doesNotContain("lib.4242");
    assertThat(git.git("branch", "--list", "abc-1-*")).contains("abc-1-slug");
  }

  @Test
  void whenDoneRunsWithOneLandedAgentBranchThenItIsRemovedAndTheEndGoesOn() throws Exception {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository).branch("worktree-agent-1", "a.txt", "a", "first");
    git.git("cherry-pick", "worktree-agent-1");
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .state("pid", "4242\n")
            .budget("budget STOP spent", 4)
            .ports(
                new TestPortsBuilder()
                    .repo(new GitRepo(programs, repository))
                    .loopProcesses(new ProcessRow(4243, 4242, "claude --session-id s-1", "", ""))
                    .build());

    int exit = new CommandLine(new DoneVerb(loop.build())).execute();

    assertThat(exit).isZero();
    assertThat(git.git("branch", "--list", "worktree-agent-*")).isEmpty();
  }
}
