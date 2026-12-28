package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.index.SummariesFile;
import dev.hodos.core.index.GeneratedSummary;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;
import java.util.Set;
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
  void writeWithStateAndConfigElsewhereKeepsTheIndexAndTheSummariesThereAndGainsNoFileInTheTree(
      @TempDir Path other) throws IOException {
    new TestIndexTreeBuilder(root).write();
    Files.writeString(
        other.resolve("hodos.yml"),
        "model: {driver: openai-compatible, endpoint: 'http://127.0.0.1:1/v1', name: m,"
            + " local: true}\n");
    new SummariesFile(other, "state/summaries.json")
        .write(
            List.of(
                GeneratedSummary.of(
                    "check#requirement:gates",
                    TestIndexTreeBuilder.REQUIREMENT,
                    "check: A gate reads.",
                    List.of("gate reading"),
                    "m")));
    final byte[] kept = Files.readAllBytes(other.resolve("state/summaries.json"));
    Set<PosixFilePermission> locked = PosixFilePermissions.fromString("r-xr-xr-x");
    Set<PosixFilePermission> open = PosixFilePermissions.fromString("rwxr-xr-x");
    StringWriter out = new StringWriter();
    int exit;
    Files.setPosixFilePermissions(root, locked);
    try {
      exit =
          Hodos.commandLine()
              .setOut(new PrintWriter(out))
              .execute(
                  "--state",
                  other.resolve("state").toString(),
                  "--config",
                  other.resolve("hodos.yml").toString(),
                  "index",
                  "--write",
                  root.toString());
    } finally {
      Files.setPosixFilePermissions(root, open);
    }

    assertThat(exit).isZero();
    assertThat(out.toString()).startsWith("0 model calls, 1 requirements kept in");
    assertThat(root.resolve(".hodos")).doesNotExist();
    assertThat(other.resolve("state/index")).isDirectory();
    assertThat(Files.readAllBytes(other.resolve("state/summaries.json"))).isEqualTo(kept);
  }

  @Test
  void writeWithStateKeepsConfiguredSummariesFileWhereTheConfigurationNamesIt(@TempDir Path other)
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
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("--state", other.toString(), "index", "--write", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).startsWith("0 model calls, 1 requirements kept in");
    assertThat(other.resolve("summaries.json")).doesNotExist();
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
    String file = TestIndexFolderBuilder.bytes(root);

    int exit =
        Hodos.commandLine().setOut(new PrintWriter(second)).execute("index", root.toString());
    Hodos.commandLine().setOut(new PrintWriter(search)).execute("search", "zebra", root.toString());

    assertThat(exit).isZero();
    assertThat(second.toString()).isEqualTo(first.toString()).isEqualTo(without.toString());
    assertThat(search.toString()).isEqualTo(withoutSearch.toString());
    assertThat(TestIndexFolderBuilder.bytes(root)).isEqualTo(file);
  }
}
