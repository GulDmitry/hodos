package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NavBenchCommandTest {

  @TempDir private Path root;

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "'nav: {arms: [oracle], seeds: 2}' | a bench runs 3 seeds or more, and the key `nav.seeds`"
            + " names 2",
        "'nav: {arms: [oracle, flat]}' | the arm `flat` needs a model, and hodos.yml names none"
            + " under the key `model`",
        "'nav: {arms: [per-context]}' | `per-context` compares stores, and the tree holds one:"
            + " `business/billing`"
      })
  void configurationTheBenchCannotRunExitsTwoNamingWhy(String configuration, String reason)
      throws IOException {
    Files.writeString(root.resolve("hodos.yml"), configuration + "\n");
    Files.createDirectories(root.resolve("cases"));
    Files.createDirectories(root.resolve("business/billing/invoice"));
    Files.writeString(
        root.resolve("business/billing/invoice/spec.md"),
        """
        # invoice Specification

        ## Requirements

        ### Requirement: Rule
        A rule SHALL hold.
        """);
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute(
                "nav",
                "bench",
                root.resolve("cases").toString(),
                "--tree",
                root.toString(),
                "--minutes",
                "1");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains(reason);
  }

  @Test
  void benchOverNoCasesClearsTheLogAndTheTranscriptsAnEarlierBenchLeft() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.createDirectories(root.resolve("cases"));
    Path old = root.resolve("stand/transcripts/" + root.getFileName() + "/gone.oracle.1.json");
    Files.createDirectories(old.getParent());
    Files.writeString(old, "{}\n");
    Files.writeString(root.resolve("stand/runs.log"), "an earlier run\n");

    Hodos.commandLine()
        .execute(
            "nav",
            "bench",
            root.resolve("cases").toString(),
            "--tree",
            root.toString(),
            "--minutes",
            "1",
            "--out",
            root.resolve("stand").toString());

    assertThat(old).doesNotExist();
    assertThat(root.resolve("stand/runs.log")).doesNotExist();
  }

  @Test
  void parallelBenchLogsItsRunsInCaseArmAndSeedOrder() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/a.yml"),
        "id: a\ntask: Which rule holds for tokens?\nclass: control\ngap: tokens\n");
    Files.writeString(
        root.resolve("cases/b.yml"),
        "id: b\ntask: Which rule holds for secrets?\nclass: control\ngap: secrets\n");

    Hodos.commandLine()
        .execute(
            "nav",
            "bench",
            root.resolve("cases").toString(),
            "--tree",
            root.toString(),
            "--minutes",
            "1",
            "--parallel",
            "2",
            "--out",
            root.resolve("stand").toString());

    assertThat(Files.readAllLines(root.resolve("stand/runs.log")))
        .extracting(line -> String.join(" ", List.of(line.split("\t")).subList(1, 4)))
        .containsExactly(
            "a oracle seed 1",
            "a oracle seed 2",
            "a oracle seed 3",
            "b oracle seed 1",
            "b oracle seed 2",
            "b oracle seed 3");
  }

  @ParameterizedTest
  @CsvSource({"--minutes, 0, 1", "--parallel, 1, 0"})
  void optionUnderOneExitsTwoNamingIt(String option, String minutes, String parallel)
      throws IOException {
    Files.createDirectories(root.resolve("cases"));
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute(
                "nav",
                "bench",
                root.resolve("cases").toString(),
                "--tree",
                root.toString(),
                "--minutes",
                minutes,
                "--parallel",
                parallel);

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString().lines().findFirst())
        .hasValueSatisfying(line -> assertThat(line).startsWith("the option `" + option + "`"));
  }

  @Test
  void benchGivenOneOfTwoCasesLogsTheRunsOfThatCaseAlone() throws IOException {
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/kept.yml"),
        "id: kept\ntask: Which rule holds for tokens?\nclass: control\ngap: tokens\n");
    Files.writeString(
        root.resolve("cases/left.yml"),
        "id: left\ntask: Which rule holds for secrets?\nclass: control\ngap: secrets\n");

    Hodos.commandLine()
        .execute(
            "nav",
            "bench",
            root.resolve("cases").toString(),
            "--cases",
            "kept",
            "--tree",
            root.toString(),
            "--minutes",
            "1",
            "--out",
            root.resolve("stand").toString());

    assertThat(Files.readAllLines(root.resolve("stand/runs.log")))
        .extracting(line -> line.split("\t", -1)[1])
        .containsOnly("kept");
  }

  @Test
  void benchGivenAnIdNoCaseHasExitsTwoNamingIt() throws IOException {
    Files.createDirectories(root.resolve("cases"));
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute(
                "nav",
                "bench",
                root.resolve("cases").toString(),
                "--cases",
                "ABC-42",
                "--tree",
                root.toString(),
                "--minutes",
                "1");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("no case has the id `ABC-42`");
  }

  @Test
  void benchGivenTwoModelFoldersLogsEveryCaseUnderEachFolderName() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "nav: {arms: [oracle], seeds: 3}\n");
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/only.yml"),
        "id: only\ntask: Which rule holds for tokens?\nclass: control\ngap: tokens\n");
    Files.createDirectories(root.resolve("models/small"));
    Files.writeString(
        root.resolve("models/small/hodos.yml"),
        "model: {driver: openai-compatible, endpoint: 'http://localhost:11434/v1', name: small,"
            + " local: true}\n");
    Files.createDirectories(root.resolve("models/large"));
    Files.writeString(
        root.resolve("models/large/hodos.yml"),
        "model: {driver: openai-compatible, endpoint: 'http://localhost:11434/v1', name: large,"
            + " local: true}\nnav: {price: {input: 1.5, output: 6}}\n");

    Hodos.commandLine()
        .execute(
            "nav",
            "bench",
            root.resolve("cases").toString(),
            "--tree",
            root.toString(),
            "--minutes",
            "1",
            "--model",
            root.resolve("models/small").toString(),
            "--model",
            root.resolve("models/large").toString(),
            "--out",
            root.resolve("stand").toString());

    assertThat(List.of("small", "large"))
        .allSatisfy(model ->
            assertThat(Files.readAllLines(root.resolve("stand/" + model + "/runs.log")))
                .hasSize(3));
  }

  @ParameterizedTest
  @CsvSource({"bench, --minutes, 1", "ablate, --defect, duplicate-title"})
  void navCommandOverSeveralTreesWithStateExitsTwoNamingTheOptionAndWhyAndRunsNothing(
      String verb, String option, String value) throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.createDirectories(root.resolve("cases"));
    StringWriter out = new StringWriter();
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .setErr(new PrintWriter(err))
            .execute(
                "--state",
                root.resolve("state").toString(),
                "nav",
                verb,
                root.resolve("cases").toString(),
                "--tree",
                root.toString(),
                option,
                value);

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("--state", "one folder cannot hold several trees");
    assertThat(out.toString()).isEmpty();
    assertThat(root.resolve("state")).doesNotExist();
  }
}
