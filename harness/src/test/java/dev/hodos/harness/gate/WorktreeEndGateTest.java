package dev.hodos.harness.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeBudget;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeRepo;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestContextBuilder;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.seam.BudgetReading;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WorktreeEndGateTest {

  @TempDir Path repository;
  private final StringWriter terminal = new StringWriter();
  private final FakeClock clock = new FakeClock(Instant.parse("2026-01-05T08:00:00Z"));

  @Test
  void whenNothingWasCommittedSinceTheLoopsStartThenGateRunsNothingAndExits0() throws Exception {
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/start"), "abc123\n");
    FakeScriptedPrograms programs = new FakeScriptedPrograms(Map.of(), clock, Duration.ZERO);

    int exit =
        new WorktreeEndGate(
                new TestContextBuilder(repository)
                    .ports(
                        new TestPortsBuilder()
                            .programs(programs)
                            .repo(new FakeRepo("abc123", "release"))
                            .clock(clock)
                            .build())
                    .build(terminal),
                new FakeBudget(new BudgetReading("", 0), new BudgetReading("", 0)))
            .run();

    assertThat(exit).isZero();
    assertThat(programs.ran()).isEmpty();
  }

  @Test
  void whenGateRunsThenTheSuitesRunInADetachedWorktreeOfHeadRemovedBeforeTheRunAndAfterARed()
      throws Exception {
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/start"), "0ld5tart\n");
    String tree = repository.resolve(".claude/worktrees/end-gate").toString();
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of(tree + "/gradlew gate --rerun-tasks", new Outcome(1, "", "", false)),
            clock,
            Duration.ZERO);

    int exit =
        new WorktreeEndGate(
                new TestContextBuilder(repository)
                    .ports(
                        new TestPortsBuilder()
                            .programs(programs)
                            .repo(new FakeRepo("abc123", "release"))
                            .clock(clock)
                            .build())
                    .build(terminal),
                new FakeBudget(new BudgetReading("", 0), new BudgetReading("", 0)))
            .run();

    assertThat(exit).isEqualTo(1);
    assertThat(programs.ran())
        .extracting(Program::command)
        .containsExactly(
            List.of("git", "worktree", "remove", "-f", "-f", tree),
            List.of("git", "worktree", "prune"),
            List.of("git", "worktree", "add", "-q", "--detach", tree, "abc123"),
            List.of(tree + "/gradlew", "gate", "--rerun-tasks"),
            List.of("git", "worktree", "remove", "-f", "-f", tree));
    assertThat(repository.resolve("local/loop/gated")).hasContent("abc123\n");
  }

  @Test
  void whenOnBatteryAtItsFloorThenTheEndGateIsDeferred() {
    FakeScriptedPrograms programs = new FakeScriptedPrograms(Map.of(), clock, Duration.ZERO);

    int exit =
        new WorktreeEndGate(
                new TestContextBuilder(repository)
                    .ports(new TestPortsBuilder().programs(programs).clock(clock).build())
                    .build(terminal),
                new FakeBudget(new BudgetReading("", 0), new BudgetReading("battery 9 %", 4)))
            .run();

    assertThat(exit).isZero();
    assertThat(programs.ran()).isEmpty();
    assertThat(terminal.toString()).contains("on battery at its floor; the end gate is deferred");
  }
}
