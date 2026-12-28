package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NeighboursCommandTest {

  @TempDir private Path root;

  @Test
  void neighboursWithEdgeGovernsListsWhatThatKindReachesAndNothingElse() throws IOException {
    Files.createDirectories(root.resolve("profiles/adr"));
    Files.writeString(
        root.resolve("profiles/adr/profile.yml"),
        """
        profile: adr
        version: 1
        schema: hodos-profile/1
        files:
          - { id: page, glob: "*.md" }
        scopes:
          corpus: {}
        namespaces:
          requirement: { declared-in: corpus, reach: corpus }
          decision: { declared-in: corpus, reach: corpus }
        nodes:
          - kind: requirement
            in: page
            select: heading
            levels: [2]
            pattern: '^(?P<id>R\\d+)\\s+(?P<title>.+)$'
            namespace: requirement
          - kind: decision
            in: page
            select: field-table
            id: { heading-pattern: '^(?P<id>D\\d+)\\b' }
            namespace: decision
            fields:
              Applied in: { edge: governs, targets: [requirement] }
        mentions:
          - { pattern: '\\b(?P<id>R\\d+)\\b', namespace: requirement, edge: mentions }
          - { pattern: '\\b(?P<id>D\\d+)\\b', namespace: decision, edge: mentions }
        """);
    Files.writeString(root.resolve("hodos.yml"), "profile: adr\n");
    Files.writeString(
        root.resolve("decisions.md"),
        """
        # Decisions

        ## R1 Gates read
        A gate reads.

        ## R2 Gates stop
        A gate stops.

        ## R3 Gates log
        A gate logs, as D7 says.

        ## D7 One tree

        | Field | Value |
        |-------|-------|
        | Applied in | R1, R2 |
        """);
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("neighbours", "#decision:D7", "--edge", "governs", "--tree", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString())
        .isEqualTo("governs out #requirement:R1\ngoverns out #requirement:R2\n");
  }

  @Test
  void requirementNamingDeclaredClassListsItsCodeSymbol() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.createDirectories(root.resolve("src/main/java/demo"));
    Files.writeString(root.resolve("src/main/java/demo/LinksGate.java"), "class LinksGate {}\n");
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        """
        # check Specification

        ## Requirements

        ### Requirement: Gates
        A gate SHALL read (`LinksGate`).
        """);
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute(
                "neighbours",
                "check#requirement:gates",
                "--edge",
                "mentions",
                "--tree",
                root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEqualTo("mentions out #code:LinksGate\n");
  }

  @Test
  void classAddedAfterTheIndexWasWrittenIsListedByTheNextVerb() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.createDirectories(root.resolve("src/main/java/demo"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        """
        # check Specification

        ## Requirements

        ### Requirement: Gates
        A gate SHALL read (`LinksGate`).
        """);
    Hodos.commandLine().execute("index", root.toString());
    Files.writeString(root.resolve("src/main/java/demo/LinksGate.java"), "class LinksGate {}\n");
    StringWriter out = new StringWriter();

    Hodos.commandLine()
        .setOut(new PrintWriter(out))
        .execute(
            "neighbours",
            "check#requirement:gates",
            "--edge",
            "mentions",
            "--tree",
            root.toString());

    assertThat(out.toString()).isEqualTo("mentions out #code:LinksGate\n");
  }
}
