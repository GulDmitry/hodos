package dev.hodos.harness.agent;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class BriefVerbTest {

  private static final String TASK =
      """
      ---
      id: ABC-7
      ---

      ## Description

      <!-- SECTION:DESCRIPTION:BEGIN -->
      Why: the gate is slow.
      <!-- SECTION:DESCRIPTION:END -->

      ## Implementation Plan

      <!-- SECTION:PLAN:BEGIN -->
      Stream 1: skeleton
      1. Files `core/Kind.java`.
      Stream 2: gates
      2. Files `check/src/Gate.java`, `harness/src/Other.java`. WHEN a, THEN b.
      Stream 3: docs
      3. Files `docs/usage.md`.
      <!-- SECTION:PLAN:END -->

      ## Implementation Notes

      <!-- SECTION:NOTES:BEGIN -->
      Decided:
      - one choice
      Evidence: a long read
      Next action: launch.
      <!-- SECTION:NOTES:END -->
      """;

  private static final String AGENTS =
      """
      # rules

      ## Read before you plan or change

      | about to touch | read first |
      |----------------|------------|
      | a gate, a finding | [`check`](openspec/specs/check/spec.md), [`links`](openspec/specs/links/spec.md) |
      | the graph | [`graph`](openspec/specs/graph/spec.md) |
      | a test | [`testing`](docs/rules/testing.md) |
      | a style | [`style`](docs/rules/style.md) |
      | a comment | [`style`](docs/rules/style.md) |
      | a doc | [`style`](docs/rules/style.md) |

      ## Code
      """;

  @TempDir private Path repository;

  @Test
  void whenAPlanNamesStreamTwoWithCheckFilesThenTheBriefHoldsOnlyThatBlockAndTheGateRow()
      throws Exception {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.writeString(repository.resolve("backlog/tasks/abc-7 - gates.md"), TASK);
    Files.writeString(repository.resolve("AGENTS.md"), AGENTS);
    TestLoopBuilder loop = new TestLoopBuilder(repository);

    int exit = new CommandLine(new BriefVerb(loop.build())).execute("ABC-7", "2");

    Path brief = repository.resolve("local/loop/briefs/ABC-7-2.md");
    assertThat(exit).isZero();
    assertThat(loop.terminal()).isEqualTo(brief + "\n");
    assertThat(brief)
        .content()
        .contains("Why: the gate is slow.")
        .contains("- one choice")
        .contains("Stream 2: gates")
        .contains("`check/src/Gate.java`")
        .contains("Next action: launch.")
        .contains("| a gate, a finding |")
        .doesNotContain("Stream 1: skeleton")
        .doesNotContain("Stream 3: docs")
        .doesNotContain("| the graph |")
        .doesNotContain("| a test |");
  }

  @Test
  void whenAgentsTableGainsARowThenTheBriefFollowsItWithNoCodeChange() throws Exception {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.writeString(repository.resolve("backlog/tasks/abc-7 - gates.md"), TASK);
    Files.writeString(
        repository.resolve("AGENTS.md"),
        AGENTS.replace(
            "## Code", "| a harness | [`harness`](openspec/specs/harness/spec.md) |\n\n## Code"));
    TestLoopBuilder loop = new TestLoopBuilder(repository);

    new CommandLine(new BriefVerb(loop.build())).execute("ABC-7", "2");

    assertThat(repository.resolve("local/loop/briefs/ABC-7-2.md"))
        .content()
        .contains("| a gate, a finding |")
        .contains("| a harness |");
  }

  @Test
  void whenTheStreamIsNotInThePlanThenExitIsTwoAndNoFileIsWritten() throws Exception {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.writeString(repository.resolve("backlog/tasks/abc-7 - gates.md"), TASK);
    Files.writeString(repository.resolve("AGENTS.md"), AGENTS);
    TestLoopBuilder loop = new TestLoopBuilder(repository);

    int exit = new CommandLine(new BriefVerb(loop.build())).execute("ABC-7", "9");

    assertThat(exit).isEqualTo(2);
    assertThat(loop.terminal()).contains("ABC-7 has no `Stream 9:` block in its plan");
    assertThat(repository.resolve("local/loop/briefs")).doesNotExist();
  }
}
