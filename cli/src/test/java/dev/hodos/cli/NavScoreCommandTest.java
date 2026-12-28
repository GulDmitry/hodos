package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NavScoreCommandTest {

  @TempDir private Path root;

  @Test
  void storedTranscriptReplaysToTheSameScore() throws IOException {
    Files.createDirectories(root.resolve("one/openspec/specs/check"));
    Files.writeString(root.resolve("one/hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.writeString(
        root.resolve("one/openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/a.yml"),
        """
        id: a
        task: What does a gate do?
        gold: ['check#requirement:gates']
        class: single
        owes: nav#cases
        corpus: one
        """);
    StringWriter bench = new StringWriter();
    StringWriter score = new StringWriter();
    Hodos.commandLine()
        .setOut(new PrintWriter(bench))
        .execute(
            "nav",
            "bench",
            root.resolve("cases").toString(),
            "--tree",
            root.resolve("one").toString(),
            "--minutes",
            "1",
            "--out",
            root.resolve("stand").toString());

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(score))
            .execute(
                "nav",
                "score",
                root.resolve("cases").toString(),
                root.resolve("stand/transcripts").toString());

    assertThat(exit).isZero();
    assertThat(bench.toString())
        .startsWith("expected 1 minutes; the hang guard stops the bench at 3\n")
        .contains("oracle: recall 1.00, precision 1.00, f1 1.00");
    assertThat(score.toString())
        .contains("totals: 3 with gold, recall 1.00, precision 1.00, f1 1.00;");
    assertThat(Files.readAllLines(root.resolve("stand/runs.log"))).hasSize(3);
  }

  @Test
  void storedTranscriptsOfAnArmAreReportedAsTheBilledInputTokensTheBenchReports()
      throws IOException {
    Files.createDirectories(root.resolve("one/openspec/specs/check"));
    Files.writeString(root.resolve("one/hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.writeString(
        root.resolve("one/openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/a.yml"),
        """
        id: a
        task: What does a gate do?
        gold: ['check#requirement:gates']
        class: single
        owes: nav#cases
        corpus: one
        """);
    Hodos.commandLine()
        .setOut(new PrintWriter(new StringWriter()))
        .execute(
            "nav",
            "bench",
            root.resolve("cases").toString(),
            "--tree",
            root.resolve("one").toString(),
            "--minutes",
            "1",
            "--out",
            root.resolve("stand").toString());
    try (Stream<Path> stored = Files.walk(root.resolve("stand/transcripts"))) {
      for (Path file : stored.filter(path -> path.toString().endsWith(".json")).toList()) {
        Files.writeString(
            file,
            Files.readString(file).replaceAll("\"inputTokens\"\\s*:\\s*0", "\"inputTokens\": 100"));
      }
    }
    StringWriter score = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(score))
            .execute(
                "nav",
                "score",
                root.resolve("cases").toString(),
                root.resolve("stand/transcripts").toString());

    assertThat(exit).isZero();
    assertThat(score.toString()).endsWith("oracle: 300 billed\n");
  }

  @Test
  void caseTheBenchRanAsControlIsScoredAsThatControl() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/a.yml"),
        """
        id: a
        task: What does a gate do?
        gold: ['check#requirement:gates']
        class: single
        owes: nav#cases
        corpus: elsewhere
        """);
    StringWriter score = new StringWriter();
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

    Hodos.commandLine()
        .setOut(new PrintWriter(score))
        .execute(
            "nav",
            "score",
            root.resolve("cases").toString(),
            root.resolve("stand/transcripts").toString());

    assertThat(score.toString())
        .contains("totals: 0 with gold")
        .contains("3 controls, abstained 1.00");
  }

  private void tree() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(root.resolve("hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/a.yml"),
        """
        id: a
        task: What does a gate do?
        gold: ['check#requirement:gates']
        class: single
        owes: nav#cases
        """);
    Files.writeString(
        root.resolve("cases/b.yml"),
        """
        id: b
        task: What does a gate read?
        gold: ['check#requirement:gates']
        class: single
        owes: nav#cases
        """);
  }

  private void run(String out, String cases) {
    Hodos.commandLine()
        .setOut(new PrintWriter(new StringWriter()))
        .execute(
            "nav",
            "run",
            root.resolve("cases").toString(),
            "--tree",
            root.toString(),
            "--arm",
            "oracle",
            "--cases",
            cases,
            "--out",
            root.resolve(out).toString());
  }

  private void costing(String out, int input) throws IOException {
    try (Stream<Path> stored = Files.walk(root.resolve(out))) {
      for (Path file : stored.filter(path -> path.toString().endsWith(".json")).toList()) {
        Files.writeString(
            file,
            Files.readString(file)
                .replaceAll("\"inputTokens\"\\s*:\\s*0", "\"inputTokens\": " + input));
      }
    }
  }

  @Test
  void armWithEqualF1AndLowerBilledTokensReadsPrecisionHoldsAndTokensHolds() throws IOException {
    tree();
    run("arm", "a,b");
    run("base", "a,b");
    costing("arm", 100);
    costing("base", 900);
    StringWriter score = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(score))
            .execute(
                "nav",
                "score",
                root.resolve("cases").toString(),
                root.resolve("arm").toString(),
                "--against",
                root.resolve("base").toString());

    assertThat(exit).isZero();
    assertThat(score.toString())
        .contains("precision: holds; f1 +0.00")
        .contains("tokens: holds; billed -800.00")
        .contains("weaker model: unmeasured\n")
        .contains("wins: yes\n");
  }

  @Test
  void baselineAndArmHoldingDifferentCasesExitTwoNamingTheCases() throws IOException {
    tree();
    run("arm", "a,b");
    run("base", "a");
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute(
                "nav",
                "score",
                root.resolve("cases").toString(),
                root.resolve("arm").toString(),
                "--against",
                root.resolve("base").toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("only in `oracle`: [b]");
  }
}
