package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NavRunCommandTest {

  @TempDir private Path root;

  @Test
  void oracleArmPrintsEachChosenCaseScoredRecallOneAndTheTotals() throws IOException {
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
        """);
    Files.writeString(
        root.resolve("cases/b.yml"),
        "id: b\ntask: Which rule holds for secrets?\nclass: control\ngap: secrets\n");
    Files.writeString(
        root.resolve("cases/c.yml"),
        "id: c\ntask: Which rule holds for tokens?\nclass: control\ngap: tokens\n");
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute(
                "nav",
                "run",
                root.resolve("cases").toString(),
                "--tree",
                root.toString(),
                "--arm",
                "oracle",
                "--cases",
                "a,b");

    assertThat(exit).isZero();
    assertThat(out.toString())
        .startsWith(
            "case recall precision f1 tokens first-gold hops gold-share wrong-tool ending\n"
                + "a 1.00 1.00")
        .contains("\nb 0.00 0.00 0.00 0 - 0 0.00 0 answered\n")
        .contains(
            "totals: 1 with gold, recall 1.00, precision 1.00, f1 1.00; 1 controls,"
                + " abstained 1.00;")
        .doesNotContain("\nc ");
  }

  @Test
  void formatJsonPrintsTheReportAsOneJsonDocument() throws IOException {
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/b.yml"),
        "id: b\ntask: Which rule holds for secrets?\nclass: control\ngap: secrets\n");
    StringWriter out = new StringWriter();

    Hodos.commandLine()
        .setOut(new PrintWriter(out))
        .execute(
            "nav",
            "run",
            root.resolve("cases").toString(),
            "--tree",
            root.toString(),
            "--arm",
            "oracle",
            "--format",
            "json");

    assertThat(out.toString()).startsWith("{\n  \"cases\" : [ {\n    \"id\" : \"b\",");
  }

  @Test
  void caseNamingRequirementTheTreeLacksExitsTwoNamingBoth() throws IOException {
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
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute(
                "nav",
                "run",
                root.resolve("cases").toString(),
                "--tree",
                root.toString(),
                "--arm",
                "oracle");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString())
        .contains(
            "case `a` names the requirement `check#requirement:gates`, which the tree does not"
                + " hold");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      quoteCharacter = '"',
      value = {
        "\"\" | the arm `flat` needs a model, and hodos.yml names none under the key `model`",
        "model: {driver: anthropic-messages, endpoint: 'https://abc.invalid/v1', name: abc,"
            + " key-variable: HODOS_ABC_42_UNSET} | the key `model.key-variable` names"
            + " `HODOS_ABC_42_UNSET`, which the environment does not set",
        "{model: {driver: anthropic-messages, endpoint: 'https://abc.invalid/v1', name: abc,"
            + " key-variable: HODOS_ABC_42_UNSET}, corpus: {private: true}} | the key"
            + " `corpus.private` marks the corpus private, and the key `model.local` does not mark"
            + " the model local, nor is it `claude-cli`"
      })
  void armNeedingModelWithNoneUnsetKeyOrPrivateCorpusExitsTwoNamingTheKeysAndCallsNoModel(
      String configuration, String reason) throws IOException {
    Files.writeString(root.resolve("hodos.yml"), configuration + "\n");
    Files.createDirectories(root.resolve("cases"));
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("nav", "run", root.resolve("cases").toString(), "--tree", root.toString());

    assertThat(List.of(exit, err.toString().lines().findFirst().orElse("")))
        .containsExactly(2, reason);
  }

  @Test
  void privateCorpusWithAHostedDriverExitsTwoNamingBothKeysAndCallsNoModel() throws IOException {
    Files.writeString(
        root.resolve("hodos.yml"),
        """
        model: {driver: openai-compatible, endpoint: 'https://abc.invalid/v1', name: abc}
        corpus: {private: true}
        """);
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/a.yml"),
        "id: a\ntask: What does a gate do?\nclass: control\ngap: gates\n");
    StringWriter err = new StringWriter();
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .setOut(new PrintWriter(out))
            .execute("nav", "run", root.resolve("cases").toString(), "--tree", root.toString());

    assertThat(List.of(exit, out.toString())).containsExactly(2, "");
    assertThat(err.toString()).contains("`corpus.private`", "`model.local`", "`claude-cli`");
  }

  @Test
  void runPastTheKeyNavCeilingRunEndsExitOneNamingTheKey() throws IOException {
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
        """);
    Path claude = root.resolve("claude");
    Files.writeString(
        claude,
        "#!/bin/sh\ncat > /dev/null\n"
            + "printf '%s' '{\"is_error\":false,\"structured_output\":{\"tool\":\"answer\","
            + "\"ids\":\"check#requirement:gates\"},\"usage\":{\"input_tokens\":1000000,"
            + "\"output_tokens\":1}}'\n");
    Files.setPosixFilePermissions(claude, PosixFilePermissions.fromString("rwx------"));
    Files.writeString(
        root.resolve("hodos.yml"),
        "model: {driver: claude-cli, name: abc-1, command: "
            + claude
            + "}\n"
            + "nav: {price: {input: 1, output: 1}, ceiling: {run: 0.5}}\n");
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("nav", "run", root.resolve("cases").toString(), "--tree", root.toString());

    assertThat(List.of(exit, err.toString().contains("past the key `nav.ceiling.run`")))
        .containsExactly(1, true);
  }

  @Test
  void idNoCaseHoldsExitsTwoNamingIt() throws IOException {
    Files.createDirectories(root.resolve("cases"));
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute(
                "nav",
                "run",
                root.resolve("cases").toString(),
                "--tree",
                root.toString(),
                "--cases",
                "abc-9");

    assertThat(List.of(exit, err.toString().lines().findFirst().orElse("")))
        .containsExactly(2, "no case has the id `abc-9`");
  }

  @Test
  void directoryOfCasesThatIsNoneExitsTwoNamingIt() {
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute(
                "nav",
                "run",
                root.resolve("cases").toString(),
                "--tree",
                root.toString(),
                "--arm",
                "oracle");

    assertThat(List.of(exit, err.toString().lines().findFirst().orElse("")))
        .containsExactly(2, "No directory of cases: " + root.resolve("cases"));
  }

  @Test
  void storeArmNamedByLabelOverTreeOfOneStoreExitsTwoNamingTheStore() throws IOException {
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/a.yml"),
        """
        id: a
        task: What does a gate do?
        gold: ['invoice#requirement:rule']
        class: single
        owes: nav#cases
        """);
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
                "run",
                root.resolve("cases").toString(),
                "--tree",
                root.toString(),
                "--arm",
                "per-context");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("`per-context`").contains("`business/billing`");
  }
}
