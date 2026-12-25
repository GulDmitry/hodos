package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.lib.PersonIdent;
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
    Path spec = root.resolve("openspec/specs/pay/spec.md");
    Files.createDirectories(spec.getParent());
    Files.createDirectories(root.resolve("src/demo"));
    Files.writeString(spec, page);
    Files.writeString(root.resolve("src/demo/Ledger.java"), "package demo;\n\nclass Ledger {}\n");
    Files.writeString(root.resolve("hodos.yml"), "code: {sources: [src]}\n");
    Files.writeString(root.resolve(".gitignore"), ".hodos/\n");
    PersonIdent author =
        new PersonIdent(
            "A", "a@example.org", Instant.parse("2026-01-10T00:00:00Z"), ZoneOffset.UTC);
    try (Git git = Git.init().setDirectory(root.toFile()).call()) {
      git.add().addFilepattern(".").call();
      git.commit().setMessage("a").setAuthor(author).setCommitter(author).setSign(false).call();
    }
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
    Path spec = root.resolve("openspec/specs/pay/spec.md");
    Files.createDirectories(spec.getParent());
    Files.createDirectories(root.resolve("src/demo"));
    Files.writeString(spec, page);
    Files.writeString(root.resolve("src/demo/Ledger.java"), "package demo;\n\nclass Ledger {}\n");
    Files.writeString(root.resolve("hodos.yml"), "code: {sources: [src]}\n");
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
