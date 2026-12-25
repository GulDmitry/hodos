package dev.hodos.harness.process;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeAgents;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeMachine;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.ProcessRow;
import dev.hodos.harness.verb.Loop;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RunningBuildsTest {

  @TempDir Path repository;

  @Test
  void whenABuildOrTestRunsInTheRepositoryOrAWorktreeThenItIsListedASpawnedAgentsOwnExcepted()
      throws Exception {
    Path worktree = repository.resolve(".claude/worktrees/abc-7-loop");
    FakeMachine machine =
        new FakeMachine(
            new FakeMachine.Readings(
                "",
                "",
                Long.MAX_VALUE,
                List.of(
                    new ProcessRow(102, 50, "java GradleWorkerMain 1", worktree.toString(), ""),
                    new ProcessRow(103, 50, "java GradleWrapperMain test", "/elsewhere", ""),
                    new ProcessRow(200, 1, "claude -p", worktree.toString(), ""),
                    new ProcessRow(201, 200, "sh ./gradlew test", worktree.toString(), ""))));
    Loop loop =
        new TestLoopBuilder(repository)
            .ports(new TestPortsBuilder().machine(machine).build())
            .realWork(
                built -> new FakeAgents(List.of("ABC-7"), List.of(200L, 201L)), RunningBuilds::new)
            .build();

    List<String> running = loop.runningWork().running();

    assertThat(running).containsExactly("  102 " + worktree + " java GradleWorkerMain 1");
  }

  @Test
  void
      whenAProcessCarriesTheLoopsPidInItsEnvironmentAndOutlivedItsSessionThenItIsStoppedTermContKillAfter10s()
          throws Exception {
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/pid"), "50\n");
    FakeClock clock = new FakeClock(Instant.parse("2026-01-05T08:00:00Z"));
    FakeMachine machine =
        new FakeMachine(
            new FakeMachine.Readings(
                "",
                "",
                Long.MAX_VALUE,
                List.of(
                    new ProcessRow(
                        60, 50, "java dev.hodos.harness.Main todo", "", "HODOS_LOOP_PID=50"),
                    new ProcessRow(70, 1, "tmux new-session", "", "TERM=x HODOS_LOOP_PID=50 A=b"),
                    new ProcessRow(80, 1, "sleep 100", "", "HODOS_LOOP_PID=500"))));
    Loop loop =
        new TestLoopBuilder(repository)
            .ports(new TestPortsBuilder().machine(machine).clock(clock).build())
            .realWork(built -> new FakeAgents(List.of(), List.of()), RunningBuilds::new)
            .build();

    List<Long> stopped = loop.runningWork().stopDetached();

    assertThat(stopped).containsExactly(70L);
    assertThat(machine.signals()).containsExactly("TERM 70", "CONT 70", "KILL 70");
    assertThat(clock.instant()).isEqualTo(Instant.parse("2026-01-05T08:00:10Z"));
  }

  @Test
  void whenATestProcessOutlivedItsParentThenItIsAnOrphanTheGateReports() {
    FakeMachine machine =
        new FakeMachine(
            new FakeMachine.Readings(
                "",
                "",
                Long.MAX_VALUE,
                List.of(
                    new ProcessRow(90, 1, "java GradleWorkerMain 3", repository.toString(), ""),
                    new ProcessRow(91, 60, "java GradleWorkerMain 4", repository.toString(), ""))));
    Loop loop =
        new TestLoopBuilder(repository)
            .ports(new TestPortsBuilder().machine(machine).build())
            .realWork(built -> new FakeAgents(List.of(), List.of()), RunningBuilds::new)
            .build();

    List<String> orphans = loop.runningWork().orphans();

    assertThat(orphans).containsExactly("  90 " + repository + " java GradleWorkerMain 3");
  }
}
