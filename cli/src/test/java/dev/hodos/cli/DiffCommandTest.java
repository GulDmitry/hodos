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

class DiffCommandTest {

  private static final String SPEC =
      """
      # pay Specification

      ## Purpose
      Paying.

      ## Requirements

      ### Requirement: A user pays
      A user SHALL pay by card.

      #### Scenario: Card
      - **WHEN** a user pays by card
      - **THEN** the order is paid

      ### Requirement: A user is refunded
      A user SHALL be refunded.

      #### Scenario: Refund
      - **WHEN** a refund is asked
      - **THEN** it is paid back
      """;

  @TempDir private Path root;

  @Test
  void diffListsEachRequirementAddedRemovedAndChangedByItsCanonicalId() throws Exception {
    Path spec = root.resolve("openspec/specs/pay/spec.md");
    Files.createDirectories(spec.getParent());
    Files.writeString(spec, SPEC);
    PersonIdent author =
        new PersonIdent(
            "A", "a@example.org", Instant.parse("2026-01-10T00:00:00Z"), ZoneOffset.UTC);
    try (Git git = Git.init().setDirectory(root.toFile()).call()) {
      git.add().addFilepattern(".").call();
      git.commit().setMessage("a").setAuthor(author).setCommitter(author).setSign(false).call();
      Files.writeString(
          spec,
          SPEC.replace("pay by card.", "pay by card or by invoice.")
              .replace("A user is refunded", "A user cancels"));
      git.add().addFilepattern(".").call();
      git.commit().setMessage("b").setAuthor(author).setCommitter(author).setSign(false).call();
    }
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("diff", "HEAD~1", "HEAD", "--tree", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString())
        .isEqualTo(
            """
            added pay#requirement:a-user-cancels
            removed pay#requirement:a-user-is-refunded
            changed pay#requirement:a-user-pays
            """);
  }

  @Test
  void diffOfOneRevisionAsJsonComparesItWithTheWorkingTree() throws Exception {
    Path spec = root.resolve("openspec/specs/pay/spec.md");
    Files.createDirectories(spec.getParent());
    Files.writeString(spec, SPEC);
    PersonIdent author =
        new PersonIdent(
            "A", "a@example.org", Instant.parse("2026-01-10T00:00:00Z"), ZoneOffset.UTC);
    try (Git git = Git.init().setDirectory(root.toFile()).call()) {
      git.add().addFilepattern(".").call();
      git.commit().setMessage("a").setAuthor(author).setCommitter(author).setSign(false).call();
    }
    Files.writeString(spec, SPEC.replace("pay by card.", "pay by card or by invoice."));
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("diff", "HEAD", "--tree", root.toString(), "--format", "json");

    assertThat(exit).isZero();
    assertThat(out.toString())
        .contains("\"kind\" : \"changed\"", "\"id\" : \"pay#requirement:a-user-pays\"")
        .doesNotContain("refunded");
  }

  @Test
  void anUnknownRevisionExitsTwoNamingIt() throws Exception {
    Git.init().setDirectory(root.toFile()).call().close();
    StringWriter err = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setErr(new PrintWriter(err));

    int exit = hodos.execute("diff", "nowhere", "--tree", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("no commit carries the revision `nowhere`");
  }
}
