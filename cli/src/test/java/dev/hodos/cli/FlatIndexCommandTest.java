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

class FlatIndexCommandTest {

  @TempDir private Path root;

  @Test
  void idsAlonePastTheCapExitOneNamingSizeAndCap() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.writeString(root.resolve("hodos.yml"), "caps: {flat-index-tokens: 5}\n");
    StringWriter out = new StringWriter();
    StringWriter err = new StringWriter();
    CommandLine hodos =
        Hodos.commandLine().setOut(new PrintWriter(out)).setErr(new PrintWriter(err));

    int exit = hodos.execute("index", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString()).isEmpty();
    assertThat(err.toString()).isEqualTo("the flat index holds 6 tokens, over its cap of 5\n");
  }

  @Test
  void flatIndexUnderItsCapIsPrintedOneLinePerRequirement() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    StringWriter out = new StringWriter();

    int exit = Hodos.commandLine().setOut(new PrintWriter(out)).execute("index", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEqualTo("check#requirement:gates A gate SHALL read.\n");
  }

  @Test
  void specUnderProfileFixturesGivesNoLineOfTheFlatIndex() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Path fixture = root.resolve("profiles/openspec/fixtures/one/specs/links/spec.md");
    Files.createDirectories(fixture.getParent());
    Files.writeString(
        fixture, "# links Specification\n\n### Requirement: Links\nA link SHALL reach.\n");
    StringWriter out = new StringWriter();

    Hodos.commandLine().setOut(new PrintWriter(out)).execute("index", root.toString());

    assertThat(out.toString()).isEqualTo("check#requirement:gates A gate SHALL read.\n");
  }

  @Test
  void shapeIdsPrintsTheIdsOnlyIndex() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("index", "--shape", "ids", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEqualTo("check#requirement:gates\n");
  }

  @Test
  void unknownShapeExitsTwoAndStandardErrorNamesEveryShape() {
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("index", "--shape", "tiny", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("full", "ids", "grouped", "terms", "capability-prefix");
  }
}
