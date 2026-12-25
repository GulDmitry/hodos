package dev.hodos.harness.run;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeBudgets;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeSessions;
import dev.hodos.harness.fake.FakeSessions.Ending;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SessionLoopTest {

  @TempDir private Path repository;
  private final FakeClock clock = new FakeClock(Instant.parse("2026-01-05T08:00:00Z"));

  @Test
  void whenTheBudgetSaysStopThenNoSessionOpensAndTheLoopEnds() throws Exception {
    FakeSessions sessions =
        new FakeSessions(
            Files.createDirectories(repository.resolve("local/loop")), clock, List.of());
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .budget(new FakeBudgets(List.of(4)))
            .ports(new TestPortsBuilder().agent(sessions).clock(clock).build());

    boolean interrupted = new SessionLoop(loop.build()).run("todo");

    assertThat(interrupted).isFalse();
    assertThat(sessions.flags()).isEmpty();
    assertThat(loop.terminal()).contains("stopped after 0 session(s)");
  }

  @ParameterizedTest
  @CsvSource({"3, 15", "2, 10"})
  void whenTheBudgetSaysWaitOrCannotBeReadThenItIsReadAgainAfterThePause(int exit, int minutes)
      throws Exception {
    FakeSessions sessions =
        new FakeSessions(
            Files.createDirectories(repository.resolve("local/loop")), clock, List.of());
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .budget(new FakeBudgets(List.of(exit, 4)))
            .ports(new TestPortsBuilder().agent(sessions).clock(clock).build());

    new SessionLoop(loop.build()).run("todo");

    assertThat(clock.instant())
        .isEqualTo(Instant.parse("2026-01-05T08:00:00Z").plus(Duration.ofMinutes(minutes)));
    assertThat(sessions.flags()).isEmpty();
  }

  @Test
  void whenOneSessionEndsHandedOffThenOneFreshOneOpensDoneThenTheLoopStops() throws Exception {
    Path state = Files.createDirectories(repository.resolve("local/loop"));
    FakeSessions sessions =
        new FakeSessions(
            state,
            clock,
            List.of(
                new Ending("handoff", Duration.ofMinutes(30), 0),
                new Ending("done", Duration.ofMinutes(30), 0)));
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .budget(new FakeBudgets(List.of(0, 0)))
            .ports(new TestPortsBuilder().agent(sessions).clock(clock).build());

    boolean interrupted = new SessionLoop(loop.build()).run("todo");

    assertThat(interrupted).isFalse();
    assertThat(sessions.flags())
        .hasSize(2)
        .allSatisfy(flags ->
            assertThat(flags)
                .containsSubsequence("--settings", state.resolve("settings.json").toString()));
    assertThat(loop.terminal()).contains("hodos-loop: session 2");
  }

  @Test
  void whenOneSessionEndsWithin2MinWithNeitherThenItIsOneCrashAndTheLoopStops() throws Exception {
    FakeSessions sessions =
        new FakeSessions(
            Files.createDirectories(repository.resolve("local/loop")),
            clock,
            List.of(new Ending("crashed", Duration.ofMinutes(1), 1)));
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .budget(new FakeBudgets(List.of(0)))
            .ports(new TestPortsBuilder().agent(sessions).clock(clock).build());

    boolean interrupted = new SessionLoop(loop.build()).run("todo");

    assertThat(interrupted).isFalse();
    assertThat(sessions.flags()).hasSize(1);
    assertThat(loop.terminal()).contains("ended within 2 min without a hand-off; stopped");
  }

  @Test
  void whenTheOwnersInterruptEndsTheSessionThenTheLoopEndsInterrupted() throws Exception {
    FakeSessions sessions =
        new FakeSessions(
            Files.createDirectories(repository.resolve("local/loop")),
            clock,
            List.of(new Ending("interrupted", Duration.ofMinutes(30), 130)));
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .budget(new FakeBudgets(List.of(0)))
            .ports(new TestPortsBuilder().agent(sessions).clock(clock).build());

    boolean interrupted = new SessionLoop(loop.build()).run("todo");

    assertThat(interrupted).isTrue();
    assertThat(repository.resolve("local/loop/interrupted")).doesNotExist();
  }
}
