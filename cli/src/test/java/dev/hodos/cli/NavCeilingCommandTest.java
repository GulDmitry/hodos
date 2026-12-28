package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NavCeilingCommandTest {

  @TempDir private Path root;

  @Test
  void requirementRankedFirstAmongRequirementsIsFoundAtOneBehindNoisierDocument()
      throws IOException {
    Files.createDirectories(root.resolve("tree/openspec/specs/check"));
    Files.createDirectories(root.resolve("tree/docs"));
    Files.writeString(root.resolve("tree/hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.writeString(
        root.resolve("tree/openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.writeString(
        root.resolve("tree/docs/gates.md"),
        "# Gates\n\nA gate reads a gate. A gate reads a gate. A gate reads a gate.\n");
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/a.yml"),
        """
        id: a
        task: gate reads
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
                "ceiling",
                root.resolve("cases").toString(),
                "--tree",
                root.resolve("tree").toString(),
                "--k",
                "1");

    assertThat(exit).isZero();
    assertThat(out.toString()).isEqualTo("k 1: 1 of 1 cases found, recall 1.00\nmrr 1.00\n");
  }

  @Test
  void requirementOnlyGlossarySynonymReachesIsNotFoundAtTwoBecauseTheShortlistHasNoSynonyms()
      throws IOException {
    Files.createDirectories(root.resolve("tree/openspec/specs/check"));
    Files.writeString(root.resolve("tree/hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.writeString(
        root.resolve("tree/glossary.md"),
        """
        # Glossary

        | Term | Aliases | Definition |
        |---|---|---|
        | ledger | zebra | A book. |
        """);
    Files.writeString(
        root.resolve("tree/openspec/specs/check/spec.md"),
        """
        # check Specification

        ## Requirements

        ### Requirement: Ledger entries
        A ledger SHALL hold entries.

        ### Requirement: Striped crossings
        A zebra SHALL cross.
        """);
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/a.yml"),
        """
        id: a
        task: ledger
        gold: ['check#requirement:striped-crossings']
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
                "ceiling",
                root.resolve("cases").toString(),
                "--tree",
                root.resolve("tree").toString(),
                "--k",
                "2");

    assertThat(exit).isZero();
    assertThat(out.toString()).isEqualTo("k 2: 0 of 1 cases found, recall 0.00\nmrr 0.00\n");
  }

  @Test
  void caseOfTheSearchArmIsPrintedAsOneTsvRowWithItsMrrAndFoundAtK() throws IOException {
    Files.createDirectories(root.resolve("tree/openspec/specs/check"));
    Files.writeString(root.resolve("tree/hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.writeString(
        root.resolve("tree/openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/a.yml"),
        """
        id: a
        task: gate reads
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
                "ceiling",
                root.resolve("cases").toString(),
                "--tree",
                root.resolve("tree").toString(),
                "--arms",
                "search",
                "--format",
                "tsv",
                "--k",
                "1");

    assertThat(exit).isZero();
    assertThat(out.toString()).isEqualTo("arm\tcase\tmrr\tfound@1\nsearch\ta\t1.00\t1\n");
  }

  @Test
  void armRankingNothingExitsTwoNamingIt() throws IOException {
    Files.createDirectories(root.resolve("tree"));
    Files.createDirectories(root.resolve("cases"));
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute(
                "nav",
                "ceiling",
                root.resolve("cases").toString(),
                "--tree",
                root.resolve("tree").toString(),
                "--arms",
                "raw");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("raw");
  }
}
