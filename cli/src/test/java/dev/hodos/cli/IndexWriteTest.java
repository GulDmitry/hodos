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

  @TempDir private Path root;

  @Test
  void writeWithNoModelConfiguredExitsTwoNamingTheKeyModelAndWritesNoFile() throws IOException {
    new TestIndexTreeBuilder(root).write();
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
    new TestIndexTreeBuilder(root).write();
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
                    TestIndexTreeBuilder.REQUIREMENT,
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
  void aKeptFileLeavesTheShippedIndexAndItsSearchByteEqualToOneWithoutIt() throws IOException {
    new TestIndexTreeBuilder(root).write();
    StringWriter without = new StringWriter();
    StringWriter withoutSearch = new StringWriter();
    Hodos.commandLine().setOut(new PrintWriter(without)).execute("index", root.toString());
    Hodos.commandLine()
        .setOut(new PrintWriter(withoutSearch))
        .execute("search", "zebra", root.toString());
    new SummariesFile(root, ".hodos/summaries.json")
        .write(
            List.of(
                GeneratedSummary.of(
                    "check#requirement:gates",
                    TestIndexTreeBuilder.REQUIREMENT,
                    "check: A gate reads.",
                    List.of("zebra crossing"),
                    "m")));
    StringWriter first = new StringWriter();
    StringWriter second = new StringWriter();
    StringWriter search = new StringWriter();
    Hodos.commandLine().setOut(new PrintWriter(first)).execute("index", root.toString());
    byte[] file = Files.readAllBytes(root.resolve(".hodos/index.json"));

    int exit =
        Hodos.commandLine().setOut(new PrintWriter(second)).execute("index", root.toString());
    Hodos.commandLine().setOut(new PrintWriter(search)).execute("search", "zebra", root.toString());

    assertThat(exit).isZero();
    assertThat(second.toString()).isEqualTo(first.toString()).isEqualTo(without.toString());
    assertThat(search.toString()).isEqualTo(withoutSearch.toString());
    assertThat(Files.readAllBytes(root.resolve(".hodos/index.json"))).isEqualTo(file);
  }
}
