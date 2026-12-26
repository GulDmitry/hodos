package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.index.SummariesFile;
import dev.hodos.core.index.GeneratedSummary;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class IndexWriteTest {

  private static final String REQUIREMENT = "### Requirement: Gates\nA gate SHALL read.\n";

  @TempDir private Path root;

  @Test
  void writeWithNoModelConfiguredExitsTwoNamingTheKeyModelAndWritesNoFile() throws IOException {
    tree();
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("index", "--write", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("under the key `model`");
    assertThat(root.resolve(".hodos/summaries.json")).doesNotExist();
  }

  @Test
  void writeOverAnUnchangedTreeWithKeptEntriesCallsNoModelAndKeepsTheFileBytes()
      throws IOException {
    tree();
    Files.writeString(
        root.resolve("hodos.yml"),
        "index-summaries: kept/summaries.json\n"
            + "model: {driver: openai-compatible, endpoint: 'http://127.0.0.1:1/v1', name: m,"
            + " local: true}\n");
    new SummariesFile(root, "kept/summaries.json")
        .write(
            List.of(
                GeneratedSummary.of(
                    "check#requirement:gates",
                    REQUIREMENT,
                    "check: A gate reads.",
                    List.of("gate reading"),
                    "m")));
    byte[] kept = Files.readAllBytes(root.resolve("kept/summaries.json"));
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("index", "--write", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).startsWith("0 model calls, 1 requirements kept in");
    assertThat(Files.readAllBytes(root.resolve("kept/summaries.json"))).isEqualTo(kept);
  }

  @Test
  void indexTwiceWithAKeptFileCallsNoModelAndPrintsEqualBytes() throws IOException {
    tree();
    new SummariesFile(root, ".hodos/summaries.json")
        .write(
            List.of(
                GeneratedSummary.of(
                    "check#requirement:gates",
                    REQUIREMENT,
                    "check: A gate reads.",
                    List.of("gate reading"),
                    "m")));
    StringWriter first = new StringWriter();
    StringWriter second = new StringWriter();
    Hodos.commandLine().setOut(new PrintWriter(first)).execute("index", root.toString());
    byte[] file = Files.readAllBytes(root.resolve(".hodos/index.json"));

    int exit =
        Hodos.commandLine().setOut(new PrintWriter(second)).execute("index", root.toString());

    assertThat(exit).isZero();
    assertThat(second.toString()).isEqualTo(first.toString()).contains("gates A gate reads.");
    assertThat(Files.readAllBytes(root.resolve(".hodos/index.json"))).isEqualTo(file);
  }

  private void tree() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n" + REQUIREMENT);
  }
}
