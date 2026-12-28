package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OrgCoverageCommandTest {

  @TempDir private Path root;

  @Test
  void coverageOverOneTreeWithItsGoldPrintsTheTotalsAndTheMissedRowsAndPrivateOnlyTheTotals()
      throws IOException {
    Files.createDirectories(root.resolve("api"));
    Files.writeString(root.resolve("hodos.yml"), "layers:\n  openapi: [api/openapi.yaml]\n");
    Files.writeString(
        root.resolve("api/openapi.yaml"),
        """
        openapi: 3.1.0
        paths:
          /orders:
            get:
              summary: list the orders
        """);
    Path gold = root.resolve("gold.tsv");
    Files.writeString(
        gold,
        """
        id\tclass\tfacts
        s1#listed\tas-is\t#operation:GET /orders
        s2#paid\tas-is\t#operation:GET /payments
        """);
    StringWriter all = new StringWriter();
    StringWriter totals = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(all))
            .execute("org", "coverage", gold.toString(), "--tree", root.toString());
    Hodos.commandLine()
        .setOut(new PrintWriter(totals))
        .execute("org", "coverage", gold.toString(), "--tree", root.toString(), "--private");

    assertThat(exit).isZero();
    assertThat(all.toString()).contains("as-is: 1 of 2 rows covered").contains("missed: s2#paid");
    assertThat(totals.toString()).contains("as-is: 1 of 2 rows covered").doesNotContain("s2#paid");
  }
}
