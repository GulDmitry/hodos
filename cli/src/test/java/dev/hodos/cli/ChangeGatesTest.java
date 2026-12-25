package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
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
    Path spec = new TestTreeBuilder(root).specNamingLedger(page);
    new TestGitRepositoryBuilder(root).commitAll("a");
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
    Path spec = new TestTreeBuilder(root).specNamingLedger(page);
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
