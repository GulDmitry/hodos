package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class ProfileSuggestCommandTest {

  @TempDir private Path root;

  @Test
  void fortyRowsStartingWithOneIdShapeDraftTheirTableRowNodeRuleWithTheCountForty()
      throws IOException {
    Files.writeString(
        root.resolve("rules.md"),
        "| Id | Rule |\n|----|------|\n"
            + "| R7 | A refund is paid once |\n".repeat(40)
            + "| note | Refunds are rare |\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("profile", "suggest", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString())
        .contains(
            "  - { kind: requirement, in: page, select: table-row,"
                + " id: { column: ['Id', 1], pattern: '^R\\d+$' } }  # 40\n");
  }

  @Test
  void suggestLeavesTheTreeUnchanged() throws IOException {
    Files.writeString(root.resolve("rules.md"), "## 1. Refunds\n");
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(new StringWriter()));

    hodos.execute("profile", "suggest", root.toString());

    assertThat(root.toFile().list()).containsExactly("rules.md");
    assertThat(root.resolve("rules.md")).hasContent("## 1. Refunds\n");
  }

  @Test
  void suggestTwiceGivesEqualDrafts() throws IOException {
    Files.writeString(
        root.resolve("rules.md"),
        "<!-- part -->\n## 1. Refunds\n\n| Id | Rule |\n|----|------|\n| REQ-1 | Paid once |\n");
    Files.writeString(
        root.resolve("index.md"), "| Use case | Goal |\n|----|----|\n| UC1 | Pay |\n");
    StringWriter first = new StringWriter();
    StringWriter second = new StringWriter();

    Hodos.commandLine()
        .setOut(new PrintWriter(first))
        .execute("profile", "suggest", root.toString());
    Hodos.commandLine()
        .setOut(new PrintWriter(second))
        .execute("profile", "suggest", root.toString());

    assertThat(first.toString()).isNotEmpty().isEqualTo(second.toString());
  }
}
