package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ImpactCommandTest {

  private final String page =
      """
      # pay Specification

      ## Purpose
      Paying.

      ## Requirements

      ### Requirement: A user pays
      A user SHALL pay through `Ledger`.

      #### Scenario: Card
      - **WHEN** a user pays by card
      - **THEN** the order is paid
      """;

  @TempDir private Path root;

  @Test
  void impactSinceARevisionListsTheRequirementsNamingEachTouchedFile() throws Exception {
    new TestTreeBuilder(root).specNamingLedger(page);
    new TestGitRepositoryBuilder(root).commitAll("a");
    Files.writeString(
        root.resolve("src/demo/Ledger.java"), "package demo;\n\nclass Ledger { int n; }\n");
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("impact", "--since", "HEAD", "--tree", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEqualTo("pay#requirement:a-user-pays: names `Ledger`\n");
  }

  @Test
  void impactOfASymbolListsItsRequirementsAsJson() throws Exception {
    new TestTreeBuilder(root).specNamingLedger(page);
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("impact", "Ledger", "--tree", root.toString(), "--format", "json");

    assertThat(exit).isZero();
    assertThat(out.toString())
        .isEqualToIgnoringWhitespace(
            """
            {"impacted": [{"id": "pay#requirement:a-user-pays", "reason": "names `Ledger`"}]}
            """);
  }
}
