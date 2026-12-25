package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppIndexScoreCommandTest {

  @TempDir private Path root;

  @Test
  void scoreOverAResultsTableOfTwoArmsPrintsEachArmTheDifferenceAndATaskLine() throws IOException {
    Path results = root.resolve("results.tsv");
    Files.writeString(
        results,
        """
        case\tarm\tseed\tpassed\ttokens\tsteps
        abc-1\tstock\t1\tfalse\t10\t2
        abc-1\tstock\t2\tfalse\t10\t2
        abc-1\tstock\t3\tfalse\t10\t2
        abc-1\tapp-index\t1\ttrue\t10\t2
        abc-1\tapp-index\t2\ttrue\t10\t2
        abc-1\tapp-index\t3\ttrue\t10\t2
        """);
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("app-index", "score", results.toString(), "--ceiling", "1000");

    assertThat(exit).isZero();
    assertThat(out.toString())
        .contains("stock: passed 0.00 of 3 runs", "app-index: passed 1.00 of 3 runs")
        .contains("app-index - stock: passed 1.00")
        .contains("abc-1: stock 0/3, app-index 3/3");
  }

  @Test
  void privateScorePrintsNoTaskId() throws IOException {
    Path results = root.resolve("results.tsv");
    Files.writeString(
        results,
        """
        case\tarm\tseed\tpassed\ttokens\tsteps
        abc-1\tstock\t1\tfalse\t10\t2
        abc-1\tstock\t2\tfalse\t10\t2
        abc-1\tstock\t3\tfalse\t10\t2
        abc-1\tapp-index\t1\ttrue\t10\t2
        abc-1\tapp-index\t2\ttrue\t10\t2
        abc-1\tapp-index\t3\ttrue\t10\t2
        """);
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("app-index", "score", results.toString(), "--ceiling", "1000", "--private");

    assertThat(exit).isZero();
    assertThat(out.toString()).contains("app-index - stock").doesNotContain("abc-1");
  }

  @Test
  void twoSeedsExitTwoNamingTheMinimum() throws IOException {
    Path results = root.resolve("results.tsv");
    Files.writeString(
        results,
        """
        case\tarm\tseed\tpassed\ttokens\tsteps
        abc-1\tstock\t1\ttrue\t10\t1
        abc-1\tstock\t2\ttrue\t10\t1
        abc-1\tapp-index\t1\ttrue\t10\t1
        abc-1\tapp-index\t2\ttrue\t10\t1
        """);
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("app-index", "score", results.toString(), "--ceiling", "1000");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("at least 3 seeds");
  }

  @Test
  void aResultsTableWithAnotherHeaderExitsTwoNamingTheHeader() throws IOException {
    Path results = root.resolve("results.tsv");
    Files.writeString(results, "task\tarm\n");
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("app-index", "score", results.toString(), "--ceiling", "1000");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("the first line is not the header");
  }
}
