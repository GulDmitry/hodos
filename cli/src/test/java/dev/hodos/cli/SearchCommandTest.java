package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SearchCommandTest {

  @TempDir private Path root;

  @Test
  void queryNoNodeHoldsGivesEmptyResultAndExitZero() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("search", "anchor", "--tree", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void kindRequirementLeavesOutTheDocumentAndCapabilityHoldingTheWord() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    StringWriter out = new StringWriter();

    Hodos.commandLine()
        .setOut(new PrintWriter(out))
        .execute("search", "check", "--kind", "requirement", "--tree", root.toString());

    assertThat(out.toString())
        .isEqualTo("check#requirement:gates requirement check: A gate SHALL read.\n");
  }

  @Test
  void continuationAfterIndexChangeSaysSoAndNamesNoPartialResult() throws IOException {
    Path spec = root.resolve("openspec/specs/check/spec.md");
    Files.createDirectories(spec.getParent());
    Files.writeString(
        spec,
        """
        # check Specification

        ## Requirements

        ### Requirement: Gates read
        A gate SHALL read the tree it is given and nothing else.

        ### Requirement: Gates report
        A gate SHALL report each finding it read once.
        """);
    Files.writeString(root.resolve("hodos.yml"), "caps: {search-tokens: 40}\n");
    StringWriter first = new StringWriter();
    Hodos.commandLine()
        .setOut(new PrintWriter(first))
        .execute("search", "gate", "--tree", root.toString());
    String id = first.toString().replaceAll("(?s).*continuation: (\\S+)\n$", "$1");
    Files.writeString(spec, "# check Specification\n");
    StringWriter out = new StringWriter();
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .setErr(new PrintWriter(err))
            .execute("search", "--continue", id, "--tree", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(out.toString()).isEmpty();
    assertThat(err.toString())
        .startsWith("the index changed since this continuation id was given; ask again without it");
  }

  @Test
  void whenPageTokensIsZeroThenTheExitCodeIsTwoNamingIt() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    StringWriter out = new StringWriter();
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .setErr(new PrintWriter(err))
            .execute("search", "gate", "--page-tokens", "0", "--tree", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(out.toString()).isEmpty();
    assertThat(err.toString()).contains("--page-tokens");
  }
}
