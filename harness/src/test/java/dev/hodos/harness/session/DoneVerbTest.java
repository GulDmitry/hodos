package dev.hodos.harness.session;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeMachine;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestLoopBuilder;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.ProcessRow;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class DoneVerbTest {

  @TempDir Path repository;

  @Test
  void whenWorkStillRunsThenDoneExits1AndListsIt() throws Exception {
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/pid"), "4242\n");
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .budget("budget STOP spent", 4)
            .running("4300 gradlew gate")
            .ports(
                new TestPortsBuilder()
                    .machine(
                        new FakeMachine(
                            new FakeMachine.Readings(
                                "", "", 0, List.of(new ProcessRow(4242, 1, "bash", "", "")))))
                    .build());

    int exit = new CommandLine(new DoneVerb(loop.build())).execute();

    assertThat(exit).isEqualTo(1);
    assertThat(loop.terminal()).contains("still running:\n4300 gradlew gate");
  }

  @Test
  void whenDoneRunsAndTheBudgetIsNotSpentThenExit1() throws Exception {
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/pid"), "4242\n");
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .budget("budget 10/50", 0)
            .ports(
                new TestPortsBuilder()
                    .machine(
                        new FakeMachine(
                            new FakeMachine.Readings(
                                "", "", 0, List.of(new ProcessRow(4242, 1, "bash", "", "")))))
                    .build());

    int exit = new CommandLine(new DoneVerb(loop.build())).execute();

    assertThat(exit).isEqualTo(1);
    assertThat(loop.terminal()).contains("refused, the budget is not spent (budget exit 0)");
  }

  @Test
  void whenDoneOwnerRunsWithBudgetLeftThenExit0AndInProgressTasksAreSetToDo() throws Exception {
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/pid"), "4242\n");
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of(
                "backlog task list --plain -s In Progress",
                new Outcome(0, "In Progress:\n  [HIGH] ABC-7 - seven\n", "", false)),
            new FakeClock(Instant.EPOCH),
            Duration.ZERO);
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .budget("budget 10/50", 0)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .machine(
                        new FakeMachine(
                            new FakeMachine.Readings(
                                "",
                                "",
                                0,
                                List.of(
                                    new ProcessRow(4242, 1, "bash", "", ""),
                                    new ProcessRow(
                                        4243, 4242, "claude --session-id s-1", "", "")))))
                    .build());

    int exit = new CommandLine(new DoneVerb(loop.build())).execute("--owner");

    assertThat(exit).isZero();
    assertThat(programs.ran())
        .extracting(program -> String.join(" ", program.command()))
        .contains("backlog task edit ABC-7 -s To Do", "sh -c sleep 3; kill -TERM 4243");
    assertThat(repository.resolve("local/loop/done")).exists();
  }
}
