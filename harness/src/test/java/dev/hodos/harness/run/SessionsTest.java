package dev.hodos.harness.run;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.agent.AgentRegistry;
import dev.hodos.harness.fake.FakeBudgets;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeEndGate;
import dev.hodos.harness.fake.FakeMachine;
import dev.hodos.harness.fake.FakeRepo;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.FakeSessions;
import dev.hodos.harness.fake.FakeSessions.Ending;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.ProcessRow;
import dev.hodos.harness.process.RunningBuilds;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// A restarted loop, so the start opens no budget and these cases need no usage report.
class SessionsTest {

  @TempDir Path repository;
  private final FakeClock clock = new FakeClock(Instant.parse("2026-01-05T08:00:00Z"));

  @Test
  void whenTheLoopEndsThenCaffeinateTheAgentsTheBuildsAndTheGradleDaemonsStopAndWorktreesArePruned()
      throws Exception {
    Path state = Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(state.resolve("restarting"), "");
    Files.writeString(state.resolve("pid"), "50\n");
    Files.createDirectories(state.resolve("agents/ABC-1"));
    Files.writeString(state.resolve("agents/ABC-1/pid"), "7\n");
    Files.createDirectories(repository.resolve(".claude/worktrees/stray"));
    Files.createDirectories(repository.resolve("harness/prompts"));
    Files.writeString(repository.resolve("harness/prompts/support.md"), "SUPPORT\n");
    Files.writeString(repository.resolve("harness/prompts/handoff.md"), "HANDOFF\n");
    FakeMachine machine =
        new FakeMachine(
            new FakeMachine.Readings(
                "",
                "",
                0,
                List.of(
                    new ProcessRow(7, 1, "claude -p", repository.toString(), ""),
                    new ProcessRow(
                        8, 1, "java GradleWrapperMain test", repository.toString(), ""))));
    FakeScriptedPrograms programs = new FakeScriptedPrograms(Map.of(), clock, Duration.ZERO);
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .budget(new FakeBudgets(List.of(0)))
            .realWork(AgentRegistry::new, RunningBuilds::new)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .machine(machine)
                    .repo(new FakeRepo("abc123", "release"))
                    .agent(
                        new FakeSessions(
                            state, clock, List.of(new Ending("done", Duration.ofMinutes(30), 0))))
                    .clock(clock)
                    .build());

    int exit =
        new Sessions(loop.build(), watch -> {})
            .run(Invocation.parse(List.of("support")).orElseThrow());

    assertThat(exit).isZero();
    assertThat(machine.signals()).contains("TERM 51", "TERM 7", "TERM 8");
    assertThat(programs.ran())
        .extracting(program -> String.join(" ", program.command()))
        .contains("./gradlew --stop");
    assertThat(repository.resolve(".claude/worktrees/stray")).doesNotExist();
  }

  @Test
  void whenTheLoopEndsAtACrashAndNoSessionGatedHeadThenTheEndGateRuns() throws Exception {
    Path state = Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(state.resolve("restarting"), "");
    Files.createDirectories(repository.resolve("harness/prompts"));
    Files.writeString(repository.resolve("harness/prompts/todo.md"), "TODO\n");
    Files.writeString(repository.resolve("harness/prompts/handoff.md"), "HANDOFF\n");
    FakeEndGate gate = new FakeEndGate();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .budget(new FakeBudgets(List.of(0)))
            .endGate(gate)
            .ports(
                new TestPortsBuilder()
                    .repo(new FakeRepo("abc123", "release"))
                    .agent(
                        new FakeSessions(
                            state, clock, List.of(new Ending("crashed", Duration.ofMinutes(1), 1))))
                    .clock(clock)
                    .build());

    new Sessions(loop.build(), watch -> {}).run(Invocation.parse(List.of("todo")).orElseThrow());

    assertThat(gate.runs()).isEqualTo(1);
  }
}
