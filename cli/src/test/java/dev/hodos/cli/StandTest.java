package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StandTest {

  private final Path root = Path.of(System.getProperty("hodos.root"));

  @TempDir private Path copy;

  @Test
  void oracleArmScoresRecallOneAndPrecisionOneOnEveryCase() throws IOException {
    Path tree = new TestTreeBuilder(copy).own("openspec/specs");
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute(
                "nav",
                "run",
                "--arm",
                "oracle",
                "--tree",
                tree.toString(),
                root.resolve("stand/cases/hodos").toString());

    assertThat(exit).isZero();
    assertThat(out.toString())
        .contains("totals: 18 with gold, recall 1.00, precision 1.00, f1 1.00; ")
        .contains("2 controls, abstained 1.00;");
  }

  @Test
  void storedTranscriptReplaysToItsRecordedScore() {
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute(
                "nav",
                "score",
                root.resolve("stand/cases/hodos").toString(),
                root.resolve("stand/transcripts/hodos").toString());

    assertThat(exit).isZero();
    assertThat(out.toString())
        .contains("totals: 18 with gold, recall 1.00, precision 1.00, f1 1.00; ")
        .contains("2 controls, abstained 1.00;");
  }
}
