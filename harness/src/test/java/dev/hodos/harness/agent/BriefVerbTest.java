package dev.hodos.harness.agent;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class BriefVerbTest {

  @TempDir private Path repository;

  @Test
  void whenOnePlanNamesStreamTwoWithCheckFilesThenTheBriefHoldsOnlyThatBlockAndTheGateRow()
      throws Exception {
    new TestBriefBuilder(repository).task().agents();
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
  void whenAgentsTableGainsOneRowThenTheBriefFollowsItWithNoCodeChange() throws Exception {
    new TestBriefBuilder(repository)
        .task()
        .agentsWithRow("| a harness | [`harness`](openspec/specs/harness/spec.md) |");
    TestLoopBuilder loop = new TestLoopBuilder(repository);

    new CommandLine(new BriefVerb(loop.build())).execute("ABC-7", "2");

    assertThat(repository.resolve("local/loop/briefs/ABC-7-2.md"))
        .content()
        .contains("| a gate, a finding |")
        .contains("| a harness |");
  }

  @Test
  void whenTheStreamIsNotInThePlanThenExitIsTwoAndNoFileIsWritten() throws Exception {
    new TestBriefBuilder(repository).task().agents();
    TestLoopBuilder loop = new TestLoopBuilder(repository);

    int exit = new CommandLine(new BriefVerb(loop.build())).execute("ABC-7", "9");

    assertThat(exit).isEqualTo(2);
    assertThat(loop.terminal()).contains("ABC-7 has no `Stream 9:` block in its plan");
    assertThat(repository.resolve("local/loop/briefs")).doesNotExist();
  }
}
