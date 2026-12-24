package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OpenCommandTest {

  @TempDir private Path root;

  @Test
  void openOfRequirementIdReturnsItAndItsScenariosAsWrittenAndNoOtherText() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        """
        # check Specification

        ## Requirements

        ### Requirement: Gates read
        A gate SHALL read.
        #### Scenario: Pure
        - **WHEN** a gate runs
        - **THEN** it reads

        ### Requirement: Gates report
        A gate SHALL report.
        """);
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("open", "check#requirement:gates-read", "--tree", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString())
        .isEqualTo(
            """
            ### Requirement: Gates read
            A gate SHALL read.
            #### Scenario: Pure
            - **WHEN** a gate runs
            - **THEN** it reads
            """);
  }

  @Test
  void openWithThreeIdsReturnsTheThreeNodesVerbatimInTheOrderAsked() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        """
        # check Specification

        ## Requirements

        ### Requirement: Gates read
        A gate SHALL read.

        ### Requirement: Gates report
        A gate SHALL report.

        ### Requirement: Gates stop
        A gate SHALL stop.
        """);
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute(
                "open",
                "check#requirement:gates-stop",
                "check#requirement:gates-read",
                "check#requirement:gates-report",
                "--tree",
                root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString())
        .isEqualTo(
            """
            ### Requirement: Gates stop
            A gate SHALL stop.

            ### Requirement: Gates read
            A gate SHALL read.

            ### Requirement: Gates report
            A gate SHALL report.
            """);
  }

  @Test
  void openOfUnknownIdExitsTwoNamingIt() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(root.resolve("openspec/specs/check/spec.md"), "# check Specification\n");
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("open", "check#requirement:no-such-requirement", "--tree", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString())
        .startsWith("no node has the id `check#requirement:no-such-requirement`\n");
  }

  @Test
  void openGivenAliasExitsTwoNamingIt() throws IOException {
    Files.createDirectories(root.resolve("profiles/shop"));
    Files.writeString(
        root.resolve("profiles/shop/profile.yml"),
        """
        profile: shop
        version: 1
        schema: hodos-profile/1
        files:
          - { id: glossary, glob: "glossary.md" }
        nodes:
          - kind: term
            in: glossary
            select: table-row
            id: { column: 1 }
            fields: { title: { column: 1 }, aliases: { column: 2 } }
        """);
    Files.writeString(root.resolve("hodos.yml"), "profile: shop\n");
    Files.writeString(
        root.resolve("glossary.md"),
        "# Glossary\n\n| Term | Aliases |\n|------|---------|\n| cart | basket |\n");
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("open", "basket", "--tree", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString())
        .startsWith("no node has the id `basket`; it is an alias of the term `cart`");
  }
}
