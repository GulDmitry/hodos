package dev.hodos.harness.board;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class ReadyVerbTest {

  @TempDir private Path repository;

  @Test
  void whenOneStepNamesNoWhenThenOrNoCommandThenExitIsOneNamingTheStep() throws Exception {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.writeString(
        repository.resolve("backlog/tasks/abc-7 - t.md"),
        """
        <!-- SECTION:PLAN:BEGIN -->
        Stream 1: a
        1. Files `a`. WHEN x THEN y. Check: `./gradlew :a:test`.
        2. Files `b`. Check: `./gradlew :b:test`.
        3. Files `c`. WHEN x THEN y.
        <!-- SECTION:PLAN:END -->
        <!-- SECTION:NOTES:BEGIN -->
        <!-- SECTION:NOTES:END -->
        """);
    TestLoopBuilder loop = new TestLoopBuilder(repository);

    int exit = new CommandLine(new ReadyVerb(loop.build())).execute("ABC-7");

    assertThat(exit).isEqualTo(1);
    assertThat(loop.terminal())
        .contains("not ready: step 2: no WHEN/THEN")
        .contains("not ready: step 3: no command")
        .doesNotContain("step 1");
  }

  @Test
  void whenOneStepNamesOneHarnessScriptThenItIsOneCommandAndOneHomeBinOneIsNot() throws Exception {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.writeString(
        repository.resolve("backlog/tasks/abc-7 - t.md"),
        """
        <!-- SECTION:PLAN:BEGIN -->
        1. Files `a`. WHEN x THEN y. Run `harness/bin/tool`.
        2. Files `b`. WHEN x THEN y. Run `~/bin/tool`.
        <!-- SECTION:PLAN:END -->
        <!-- SECTION:NOTES:BEGIN -->
        <!-- SECTION:NOTES:END -->
        """);
    TestLoopBuilder loop = new TestLoopBuilder(repository);

    int exit = new CommandLine(new ReadyVerb(loop.build())).execute("ABC-7");

    assertThat(exit).isEqualTo(1);
    assertThat(loop.terminal()).contains("not ready: step 2: no command").doesNotContain("step 1");
  }

  @Test
  void whenEveryStepIsCompleteAndNoLineIsBlockedThenExitIsZeroAndTheNotesAreCompacted()
      throws Exception {
    Path file = repository.resolve("backlog/tasks/abc-7 - t.md");
    Files.createDirectories(file.getParent());
    Files.writeString(
        file,
        """
        <!-- SECTION:PLAN:BEGIN -->
        1. Files `a`. WHEN x THEN y. Done: `./gradlew :a:test`.
        <!-- SECTION:PLAN:END -->
        <!-- SECTION:NOTES:BEGIN -->
        Next action: old.
        Next action: new.
        <!-- SECTION:NOTES:END -->
        """);
    TestLoopBuilder loop = new TestLoopBuilder(repository);

    int exit = new CommandLine(new ReadyVerb(loop.build())).execute("ABC-7");

    assertThat(exit).isZero();
    assertThat(loop.terminal()).contains("notes 2 -> 1 lines").contains("ready");
    assertThat(file).content().contains("Next action: new.").doesNotContain("Next action: old.");
  }

  @Test
  void whenOneNoteLineSaysBlockedThenExitIsOne() throws Exception {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.writeString(
        repository.resolve("backlog/tasks/abc-7 - t.md"),
        """
        <!-- SECTION:PLAN:BEGIN -->
        1. Files `a`. WHEN x THEN y. Done: `./gradlew :a:test`.
        <!-- SECTION:PLAN:END -->
        <!-- SECTION:NOTES:BEGIN -->
        BLOCKED: waits for the owner
        <!-- SECTION:NOTES:END -->
        """);
    TestLoopBuilder loop = new TestLoopBuilder(repository);

    int exit = new CommandLine(new ReadyVerb(loop.build())).execute("ABC-7");

    assertThat(exit).isEqualTo(1);
    assertThat(loop.terminal()).contains("not ready: blocked: BLOCKED: waits for the owner");
  }
}
