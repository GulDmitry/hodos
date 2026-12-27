package dev.hodos.harness.board;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeBoard;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class MeasureVerbTest {

  @TempDir private Path repository;

  @Test
  void whenTaskHoldsOneRunnableLineAndOneWithoutRunThenTheCommandRanOnceAndTheOtherIsLeft()
      throws Exception {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.writeString(
        repository.resolve("backlog/tasks/abc-7 - t.md"),
        """
        <!-- SECTION:NOTES:BEGIN -->
        Measure later: gate time | run: echo hi | page: docs/measurements/runtime.md
        Measure later: nav recall on 40 cases
        <!-- SECTION:NOTES:END -->
        """);
    FakeClock clock = new FakeClock(Instant.parse("2026-12-27T10:00:00Z"));
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of("sh -c echo hi", new Outcome(0, "hi\n", "", false)),
            clock,
            Duration.ofSeconds(7));
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(new TestPortsBuilder().clock(clock).programs(programs).build());

    int exit = new CommandLine(new MeasureVerb(loop.build())).execute("ABC-7");

    assertThat(exit).isZero();
    assertThat(programs.ran()).hasSize(1);
    assertThat(repository.resolve("local/measure/ABC-7-1.log")).hasContent("hi\n");
    assertThat(loop.terminal()).contains("left for an agent: nav recall on 40 cases");
  }

  @Test
  void whenTheCommandExitsZeroThenThePageHoldsTheNewSectionFirstTheIndexItsRowAndTheBoardTheNote()
      throws Exception {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.createDirectories(repository.resolve("docs/measurements"));
    Files.writeString(
        repository.resolve("backlog/tasks/abc-7 - t.md"),
        """
        <!-- SECTION:NOTES:BEGIN -->
        Measure later: gate time | run: echo hi | page: docs/measurements/runtime.md
        <!-- SECTION:NOTES:END -->
        """);
    Files.writeString(
        repository.resolve("docs/measurements/runtime.md"),
        "# Runtime\n\nSections newest first.\n\n## 2026-12-01 old one\n\ntext\n");
    Files.writeString(
        repository.resolve("docs/measurements.md"),
        """
        # Measurements

        | date | what | page |
        |------|-------------------|------|
        | 2026-12-01 | old | runtime |
        """);
    FakeClock clock = new FakeClock(Instant.parse("2026-12-27T10:00:00Z"));
    FakeBoard board = new FakeBoard(Map.of());
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .clock(clock)
                    .board(board)
                    .programs(
                        new FakeScriptedPrograms(
                            Map.of("sh -c echo hi", new Outcome(0, "hi\n", "", false)),
                            clock,
                            Duration.ofSeconds(7)))
                    .build());

    new CommandLine(new MeasureVerb(loop.build())).execute("ABC-7");

    assertThat(repository.resolve("docs/measurements/runtime.md"))
        .content()
        .contains("text\n")
        .containsSubsequence(
            "## 2026-12-27 gate time", "- Command: `echo hi`", "seconds: 7", "hi", "## 2026-12-01");
    assertThat(repository.resolve("docs/measurements.md"))
        .content()
        .containsSubsequence(
            "|------|",
            "| 2026-12-27 | [gate time](measurements/runtime.md#2026-12-27-gate-time) |",
            "| 2026-12-01 | old |");
    assertThat(board.notes())
        .containsExactly("ABC-7: Measured: gate time exit=0 page=docs/measurements/runtime.md");
  }

  @Test
  void whenMeasureRunsAgainThenLineWithItsMeasuredNoteDoesNotRun() throws Exception {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.writeString(
        repository.resolve("backlog/tasks/abc-7 - t.md"),
        """
        <!-- SECTION:NOTES:BEGIN -->
        Measure later: gate time | run: echo hi | page: docs/measurements/runtime.md
        Measured: gate time exit=0 page=docs/measurements/runtime.md
        <!-- SECTION:NOTES:END -->
        """);
    FakeClock clock = new FakeClock(Instant.parse("2026-12-27T10:00:00Z"));
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(Map.of(), clock, Duration.ofSeconds(7));
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(new TestPortsBuilder().clock(clock).programs(programs).build());

    int exit = new CommandLine(new MeasureVerb(loop.build())).execute("ABC-7");

    assertThat(exit).isZero();
    assertThat(programs.ran()).isEmpty();
  }

  @Test
  void whenTheEarlierRunExitedNonZeroThenMeasureRunsTheLineAgain() throws Exception {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.writeString(
        repository.resolve("backlog/tasks/abc-7 - t.md"),
        """
        <!-- SECTION:NOTES:BEGIN -->
        Measure later: gate time | run: echo hi | page: docs/measurements/runtime.md
        Measured: gate time exit=1 page=docs/measurements/runtime.md
        <!-- SECTION:NOTES:END -->
        """);
    FakeClock clock = new FakeClock(Instant.parse("2026-12-27T10:00:00Z"));
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(Map.of(), clock, Duration.ofSeconds(7));
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(new TestPortsBuilder().clock(clock).programs(programs).build());

    new CommandLine(new MeasureVerb(loop.build())).execute("ABC-7");

    assertThat(programs.ran()).hasSize(1);
  }
}
