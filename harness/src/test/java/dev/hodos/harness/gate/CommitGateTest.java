package dev.hodos.harness.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeRepo;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.StringWriter;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CommitGateTest {

  @TempDir private Path repository;
  private final StringWriter terminal = new StringWriter();
  private final FakeClock clock = new FakeClock(Instant.parse("2026-01-05T08:00:00Z"));

  @Test
  void whenCommitGateIsGreenThenHeadIsKeptAsCommitGatedAndTheNextLoopStartsItsBatchThere() {
    new CommitGate(
            new TestContextBuilder(repository)
                .ports(
                    new TestPortsBuilder()
                        .programs(new FakeScriptedPrograms(Map.of(), clock, Duration.ZERO))
                        .repo(new FakeRepo("abc123", "release"))
                        .clock(clock)
                        .build())
                .build(terminal))
        .run(List.of());

    String start =
        new CommitGate(
                new TestContextBuilder(repository)
                    .ports(new TestPortsBuilder().repo(new FakeRepo("def456", "release")).build())
                    .build(terminal))
            .batchStart();

    assertThat(start).isEqualTo("abc123");
  }

  @Test
  void whenOneNamedSuiteIsRedThenOnlyItRunsAndTheBatchStillStartsAtHead() {
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of(repository.resolve("gradlew") + " lint", new Outcome(1, "", "", false)),
            clock,
            Duration.ZERO);
    CommitGate gate =
        new CommitGate(
            new TestContextBuilder(repository)
                .ports(
                    new TestPortsBuilder()
                        .programs(programs)
                        .repo(new FakeRepo("def456", "release"))
                        .clock(clock)
                        .build())
                .build(terminal));

    int exit = gate.run(List.of("lint"));

    assertThat(exit).isEqualTo(1);
    assertThat(programs.ran())
        .extracting(Program::command)
        .containsExactly(List.of(repository.resolve("gradlew").toString(), "lint"));
    assertThat(gate.batchStart()).isEqualTo("def456");
  }

  @Test
  void whenPaceIsTurboThenTheCommitGateRunsGateWithQuick() throws Exception {
    FakeScriptedPrograms programs = new FakeScriptedPrograms(Map.of(), clock, Duration.ZERO);
    TestContextBuilder builder =
        new TestContextBuilder(repository)
            .state("pace", "turbo\n")
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(new FakeRepo("abc123", "release"))
                    .clock(clock)
                    .build());

    new CommitGate(builder.build(terminal)).run(List.of());

    assertThat(programs.ran())
        .extracting(Program::command)
        .containsExactly(List.of(repository.resolve("gradlew").toString(), "gate", "-Pquick"));
  }
}
