package dev.hodos.harness.board;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeBoard;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class MeasureVerbTest {

  @TempDir private Path repository;

  @Test
  void whenTaskHoldsOneRunnableLineAndOneWithoutRunThenTheCommandRanOnceAndTheOtherIsLeft()
      throws Exception {
    TestMeasureLoopBuilder measure =
        new TestMeasureLoopBuilder(repository)
            .task("Measure later: nav recall on 40 cases\n")
            .echoing();
    TestLoopBuilder loop = measure.build();

    int exit = new CommandLine(new MeasureVerb(loop.build())).execute("ABC-7");

    assertThat(exit).isZero();
    assertThat(measure.programs().ran()).hasSize(1);
    assertThat(repository.resolve("local/measure/ABC-7-1.log")).hasContent("hi\n");
    assertThat(loop.terminal()).contains("left for an agent: nav recall on 40 cases");
  }

  @Test
  void whenTheCommandExitsZeroThenThePageHoldsTheNewSectionFirstTheIndexItsRowAndTheBoardTheNote()
      throws Exception {
    Files.createDirectories(repository.resolve("docs/measurements"));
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
    FakeBoard board = new FakeBoard(Map.of());
    TestLoopBuilder loop =
        new TestMeasureLoopBuilder(repository).task("").echoing().board(board).build();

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
  void whenTheIndexHoldsTheSameDateRowOfEarlierPageThenTheNewRowLandsAfterItAndBeforeOlderDates()
      throws Exception {
    Files.createDirectories(repository.resolve("docs/measurements"));
    Files.writeString(
        repository.resolve("docs/measurements.md"),
        """
        # Measurements

        | date | what | page |
        |------|-------------------|------|
        | 2026-12-27 | first | [alpha](measurements/alpha.md) |
        | 2026-12-01 | old | [runtime](measurements/runtime.md) |
        """);
    TestLoopBuilder loop = new TestMeasureLoopBuilder(repository).task("").echoing().build();

    new CommandLine(new MeasureVerb(loop.build())).execute("ABC-7");

    assertThat(repository.resolve("docs/measurements.md"))
        .content()
        .containsSubsequence(
            "| 2026-12-27 | first |", "| 2026-12-27 | [gate time]", "| 2026-12-01 | old |");
  }

  @Test
  void whenMeasureRunsAgainThenLineWithItsMeasuredNoteDoesNotRun() throws Exception {
    TestMeasureLoopBuilder measure =
        new TestMeasureLoopBuilder(repository)
            .task("Measured: gate time exit=0 page=docs/measurements/runtime.md\n");

    int exit = new CommandLine(new MeasureVerb(measure.build().build())).execute("ABC-7");

    assertThat(exit).isZero();
    assertThat(measure.programs().ran()).isEmpty();
  }

  @Test
  void whenTheEarlierRunExitedNonZeroThenMeasureRunsTheLineAgain() throws Exception {
    TestMeasureLoopBuilder measure =
        new TestMeasureLoopBuilder(repository)
            .task("Measured: gate time exit=1 page=docs/measurements/runtime.md\n");

    new CommandLine(new MeasureVerb(measure.build().build())).execute("ABC-7");

    assertThat(measure.programs().ran()).hasSize(1);
  }
}
