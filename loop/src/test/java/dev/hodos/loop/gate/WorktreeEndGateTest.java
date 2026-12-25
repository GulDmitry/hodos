package dev.hodos.loop.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.loop.fake.FakeBudget;
import dev.hodos.loop.fake.FakeClock;
import dev.hodos.loop.fake.FakeRepo;
import dev.hodos.loop.fake.ScriptedPrograms;
import dev.hodos.loop.fake.TestContextBuilder;
import dev.hodos.loop.fake.TestPortsBuilder;
import dev.hodos.loop.port.Outcome;
import dev.hodos.loop.port.Program;
import dev.hodos.loop.seam.BudgetReading;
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
    ScriptedPrograms programs = new ScriptedPrograms(Map.of(), clock, Duration.ZERO);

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
    ScriptedPrograms programs =
        new ScriptedPrograms(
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
            List.of("git", "worktree", "list", "--porcelain"),
            List.of("git", "worktree", "add", "-q", "--detach", tree, "abc123"),
            List.of(tree + "/gradlew", "gate", "--rerun-tasks"),
            List.of("git", "worktree", "remove", "-f", "-f", tree));
    assertThat(repository.resolve("local/loop/gated")).hasContent("abc123\n");
  }

  @Test
  void whenOnBatteryAtItsFloorThenTheEndGateIsDeferred() {
    ScriptedPrograms programs = new ScriptedPrograms(Map.of(), clock, Duration.ZERO);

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
