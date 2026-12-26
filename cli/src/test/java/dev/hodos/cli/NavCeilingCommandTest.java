package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NavCeilingCommandTest {

  @TempDir private Path root;

  @Test
  void requirementRankedFirstAmongRequirementsIsFoundAtOneBehindANoisierDocument()
      throws IOException {
    Files.createDirectories(root.resolve("tree/openspec/specs/check"));
    Files.createDirectories(root.resolve("tree/docs"));
    Files.writeString(root.resolve("tree/hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.writeString(
        root.resolve("tree/openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.writeString(
        root.resolve("tree/docs/gates.md"),
        "# Gates\n\nA gate reads a gate. A gate reads a gate. A gate reads a gate.\n");
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/a.yml"),
        """
        id: a
        task: gate reads
        gold: ['check#requirement:gates']
        class: single
        owes: nav#cases
        corpus: one
        """);
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute(
                "nav",
                "ceiling",
                root.resolve("cases").toString(),
                "--tree",
                root.resolve("tree").toString(),
                "--k",
                "1");

    assertThat(exit).isZero();
    assertThat(out.toString()).isEqualTo("k 1: 1 of 1 cases found, recall 1.00\n");
  }
}
