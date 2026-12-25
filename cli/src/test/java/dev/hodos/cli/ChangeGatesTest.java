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
import picocli.CommandLine;

class ChangeGatesTest {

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
  void checkDriftSinceARevisionReportsTheRewordedRequirement() throws Exception {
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
    Files.writeString(spec, page.replace("pay through", "pay once through"));
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .setErr(new PrintWriter(new StringWriter()))
            .execute("check", "drift", root.toString(), "--since", "HEAD", "--no-cache");

    assertThat(exit).isZero();
    assertThat(out.toString())
        .isEqualTo(
            "openspec/specs/pay/spec.md:8: requirement `pay#requirement:a-user-pays` was reworded"
                + " while the code it names stood still: `Ledger` [drift, advisory]\n");
  }

  @Test
  void aSuspectLinkIsReportedUntilItIsStampedAgain() throws Exception {
    Path spec = root.resolve("openspec/specs/pay/spec.md");
    Files.createDirectories(spec.getParent());
    Files.createDirectories(root.resolve("src/demo"));
    Files.writeString(spec, page);
    Files.writeString(root.resolve("src/demo/Ledger.java"), "package demo;\n\nclass Ledger {}\n");
    Files.writeString(root.resolve("hodos.yml"), "code: {sources: [src]}\n");
    CommandLine hodos = Hodos.commandLine().setErr(new PrintWriter(new StringWriter()));
    hodos.execute("check", root.toString(), "--stamp", "--no-cache");
    Files.writeString(spec, page.replace("pay through", "pay once through"));
    StringWriter suspect = new StringWriter();
    StringWriter restamped = new StringWriter();

    int before =
        hodos
            .setOut(new PrintWriter(suspect))
            .execute("check", "stamps", root.toString(), "--no-cache");
    hodos
        .setOut(new PrintWriter(new StringWriter()))
        .execute("check", root.toString(), "--stamp", "--no-cache");
    int after =
        hodos
            .setOut(new PrintWriter(restamped))
            .execute("check", "stamps", root.toString(), "--no-cache");

    assertThat(before).isOne();
    assertThat(suspect.toString())
        .isEqualTo(
            "openspec/specs/pay/spec.md:9: link `pay#requirement:a-user-pays` mentions"
                + " `#code:Ledger` is suspect: its specification end changed since it was"
                + " stamped; review it and run `hodos check --stamp` [stamps]\n");
    assertThat(after).isZero();
    assertThat(restamped.toString()).isEmpty();
  }
}
