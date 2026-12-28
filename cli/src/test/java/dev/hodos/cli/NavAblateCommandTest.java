package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NavAblateCommandTest {

  @TempDir private Path root;

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "'nav: {arms: [oracle]}' | orphan | for the defect class `orphan`; write it first",
        "'nav: {arms: [oracle]}' | typo | no defect class `typo`",
        "'nav: {arms: [hybrid]}' | duplicate-title | refuses the arm `hybrid`",
        "'nav: {arms: [oracle]}' | duplicate-title | no `duplicate-title` to inject into the corpus"
      })
  void ablationThatCannotRunExitsTwoNamingWhy(String configuration, String defect, String reason)
      throws IOException {
    Files.writeString(root.resolve("hodos.yml"), configuration + "\n");
    Files.createDirectories(root.resolve("cases"));
    Files.createDirectories(root.resolve("stand/thresholds"));
    Files.writeString(
        root.resolve("stand/thresholds/duplicate-title.yml"),
        "metric: precision\nrate: 0.1\nchange: -0.05\n");
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute(
                "nav",
                "ablate",
                root.resolve("cases").toString(),
                "--defect",
                defect,
                "--tree",
                root.toString(),
                "--minutes",
                "1");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains(reason);
  }

  @Test
  void ablationOverTheOracleArmPrintsItsChangeTheThresholdAndTheCost() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.createDirectories(root.resolve("cases"));
    Files.createDirectories(root.resolve("stand/thresholds"));
    Files.writeString(
        root.resolve("stand/thresholds/orphan.yml"), "metric: recall\nrate: 0.1\nchange: -0.05\n");
    Files.writeString(root.resolve("README.md"), "# Read me\n\nSee [the guide](guide.md#start).\n");
    Files.writeString(root.resolve("guide.md"), "# Guide\n\n## Start\n\nBegin here.\n");
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute(
                "nav",
                "ablate",
                root.resolve("cases").toString(),
                "--defect",
                "orphan",
                "--tree",
                root.toString(),
                "--minutes",
                "1");

    assertThat(exit).isZero();
    assertThat(out.toString())
        .isEqualTo(
            "oracle, orphan injected at rate 0.10: recall 0.00 clean, 0.00 injected; paired change"
                + " 0.00, clustered error unknown, 95% from 0.00 to 0.00 over 0 clusters, few"
                + " clusters; threshold -0.05: advises\n"
                + "cost: 0 input and 0 output tokens, unknown\n");
  }

  @Test
  void duplicateTitlesInjectedIntoRankedRunPrintPairedMrrChangeErrorAndThresholdAndBuildNoModel()
      throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.createDirectories(root.resolve("cases"));
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.createDirectories(root.resolve("stand/thresholds"));
    Files.writeString(
        root.resolve("stand/thresholds/duplicate-title.yml"),
        "metric: mrr\nrate: 0.1\nchange: -0.05\n");
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        """
        # check Specification

        ## Requirements

        ### Requirement: Gates
        A gate SHALL read.

        ### Requirement: Ledgers
        A ledger SHALL hold entries.

        ### Requirement: Zebras
        A zebra SHALL cross.
        """);
    Files.writeString(
        root.resolve("cases/a.yml"),
        """
        id: a
        task: gate
        gold: ['check#requirement:gates']
        class: single
        owes: nav#cases
        corpus: one
        """);
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute(
                "nav",
                "ablate",
                root.resolve("cases").toString(),
                "--defect",
                "duplicate-title",
                "--tree",
                root.toString(),
                "--ranked",
                "--arms",
                "flat");

    assertThat(exit).isZero();
    assertThat(out.toString())
        .isEqualTo(
            "flat, duplicate-title injected at rate 0.10: mrr 1.00 clean, 1.00 injected; paired"
                + " change 0.00, clustered error unknown, 95% from 0.00 to 0.00 over 1 clusters,"
                + " few clusters; threshold -0.05: advises\n"
                + "ranked: no model called\n");
  }

  @Test
  void rankedRunWithNoDefectScoresEveryClassThatHasAThresholdFileAsTsv() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.createDirectories(root.resolve("cases"));
    Files.createDirectories(root.resolve("stand/thresholds"));
    Files.writeString(
        root.resolve("stand/thresholds/orphan.yml"),
        "metric: recall-at-10\nrate: 0.1\nchange: -0.05\n");
    Files.writeString(root.resolve("README.md"), "# Read me\n\nSee [the guide](guide.md#start).\n");
    Files.writeString(root.resolve("guide.md"), "# Guide\n\n## Start\n\nBegin here.\n");
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute(
                "nav",
                "ablate",
                root.resolve("cases").toString(),
                "--tree",
                root.toString(),
                "--ranked",
                "--arms",
                "search",
                "--format",
                "tsv");

    assertThat(exit).isZero();
    assertThat(out.toString())
        .isEqualTo(
            "corpus\tdefect\tarm\tmetric\tclean\tinjected\tchange\terror\tlow\thigh\tthreshold"
                + "\tverdict\n"
                + root.getFileName()
                + "\torphan\tsearch\trecall-at-10\t0.00\t0.00\t0.00\tunknown\t0.00\t0.00\t-0.05"
                + "\tadvises\n");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "'metric: recall\nrate: 0.1\nchange: -0.05\n' | needs mrr or recall-at-10",
        "'' | for the defect class `orphan`; write it first"
      })
  void rankedRunThatCannotScoreTheClassExitsTwoNamingWhy(String threshold, String reason)
      throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.createDirectories(root.resolve("cases"));
    Files.createDirectories(root.resolve("stand/thresholds"));
    if (!threshold.isEmpty()) {
      Files.writeString(
          root.resolve("stand/thresholds/orphan.yml"), threshold.replace("\\n", "\n"));
    }
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute(
                "nav",
                "ablate",
                root.resolve("cases").toString(),
                "--defect",
                "orphan",
                "--tree",
                root.toString(),
                "--ranked");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains(reason);
  }
}
