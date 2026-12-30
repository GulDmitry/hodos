package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RouteCommandTest {

  @TempDir private Path root;

  @Test
  void taskNamingPathUnderGovernsGlobPutsThatCapabilityFirst() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.createDirectories(root.resolve("openspec/specs/index"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.writeString(
        root.resolve("openspec/specs/index/spec.md"),
        """
        # index Specification

        ## Requirements

        ### Requirement: Links
        The index SHALL rank links and links.
        """);
    Files.writeString(root.resolve("hodos.yml"), "code: {governs: {check: ['check/**']}}\n");
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute(
                "route", "fix the links of check/src/LinksGate.java", "--tree", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString())
        .isEqualTo(
            """
            check#capability:check governs check/**: check#requirement:gates
            index#capability:index search: index#requirement:links
            """);
  }

  @Test
  void taskNamingNoPathRanksCapabilitiesBySearchOverItsWords() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.createDirectories(root.resolve("openspec/specs/index"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.writeString(
        root.resolve("openspec/specs/index/spec.md"),
        """
        # index Specification

        ## Requirements

        ### Requirement: Ranks
        Search SHALL rank nodes.
        """);
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("route", "rank the nodes", "--tree", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString())
        .isEqualTo("index#capability:index search: index#requirement:ranks\n");
  }

  @Test
  void treeWithNoCapabilityListsTheFilesHoldingOneWordOfTheTaskBestFirst() throws IOException {
    Files.writeString(root.resolve("a.md"), "# Alpha\n\nzebra\n");
    Files.writeString(root.resolve("b.md"), "# Beta\n\nzebra zebra zebra\n");
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("route", "zebra", "--tree", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString().lines().toList())
        .hasSize(2)
        .satisfies(lines -> assertThat(lines.getFirst()).contains("b.md").contains(" search: "))
        .satisfies(lines -> assertThat(lines.getLast()).contains("a.md").contains(" search: "));
  }

  @Test
  void taskMatchingNothingGivesEmptyAnswerAndExitZero() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute("route", "nav/src/Case.java", "--tree", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void taskNamingAnExistingFileIsRoutedWithExitZero() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(new StringWriter()))
            .execute("route", "openspec/specs/check/spec.md", "--tree", root.toString());

    assertThat(exit).isZero();
  }

  @Test
  void capOfZeroExitsTwoNamingTheKey() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.writeString(root.resolve("hodos.yml"), "caps: {route-tokens: 0}\n");
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("route", "gates", "--tree", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("`caps.route-tokens` holds no positive number");
  }

  @Test
  void helpOfRouteSaysWhatItRanks() {
    StringWriter out = new StringWriter();

    int exit = Hodos.commandLine().setOut(new PrintWriter(out)).execute("route", "--help");

    assertThat(exit).isZero();
    assertThat(out.toString()).contains("Ranks the capabilities a task touches");
  }

  @Test
  void helpOfRouteNamesTheArgumentShapeAndShowsOneExampleCall() {
    StringWriter out = new StringWriter();

    Hodos.commandLine().setOut(new PrintWriter(out)).execute("route", "--help");

    assertThat(out.toString())
        .contains("<task>")
        .contains("Words or a changed file, never a folder")
        .contains("hodos route \"fix the links of check/src/LinksGate.java\"");
  }

  @ParameterizedTest
  @ValueSource(strings = {".", "specs", ""})
  void taskNamingTheTreeOrFolderOrNothingExitsTwoWithShapeAndExample(String given)
      throws IOException {
    Files.createDirectories(root.resolve("specs"));
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("route", given, "--tree", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString())
        .contains("words or a file path it changes, never a folder or nothing")
        .contains("hodos route \"fix the links of check/src/LinksGate.java\"");
  }
}
