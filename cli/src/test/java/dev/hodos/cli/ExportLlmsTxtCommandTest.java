package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ExportLlmsTxtCommandTest {

  @TempDir private Path root;

  @Test
  void exportTwiceGivesEqualOutput() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        """
        # check Specification

        ## Requirements

        ### Requirement: Links
        A link SHALL reach a file.

        ### Requirement: Anchors
        An anchor SHALL reach a heading.

        ### Requirement: Gates
        A gate SHALL read its tree.
        """);
    StringWriter first = new StringWriter();
    Hodos.commandLine()
        .setOut(new PrintWriter(first))
        .execute("export", "llms-txt", root.toString());
    StringWriter second = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(second))
            .execute("export", "llms-txt", root.toString());

    assertThat(exit).isZero();
    assertThat(second.toString())
        .isEqualTo(first.toString())
        .contains(
            "- [Anchors](openspec/specs/check/spec.md#requirement-anchors): check: An anchor"
                + " SHALL reach a heading.\n"
                + "- [Gates](openspec/specs/check/spec.md#requirement-gates): check: A gate SHALL"
                + " read its tree.\n"
                + "- [Links](openspec/specs/check/spec.md#requirement-links): check: A link SHALL"
                + " reach a file.\n");
  }

  @Test
  void verbAfterSpecChangeAnswersFromRebuiltIndex() throws IOException {
    Path spec = root.resolve("openspec/specs/check/spec.md");
    Files.createDirectories(spec.getParent());
    Files.writeString(
        spec,
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Hodos.commandLine()
        .setOut(new PrintWriter(new StringWriter()))
        .execute("index", root.toString());
    Files.writeString(
        spec,
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL stop.\n");
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("export", "llms-txt", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString())
        .contains(
            "- [Gates](openspec/specs/check/spec.md#requirement-gates): check: A gate SHALL stop.");
  }
}
