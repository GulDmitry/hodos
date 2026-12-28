package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AdviseCommandTest {

  @TempDir private Path root;

  @Test
  void adviseOverTreePrintsEachRecommendationUnderItsMark() throws IOException, URISyntaxException {
    Path tree = new TestTreeBuilder(root).stand("advise");
    StringWriter out = new StringWriter();

    Hodos.commandLine().setOut(new PrintWriter(out)).execute("advise", tree.toString());

    assertThat(out.toString())
        .startsWith("unmeasured:\n- flatten-index: `openspec/specs/README.md`, `orders#");
  }

  @Test
  void adviseLeavesEveryFileOfTheTreeUnchangedAndExitsZero()
      throws IOException, URISyntaxException {
    Path tree = new TestTreeBuilder(root).stand("advise");
    List<String> before;
    try (Stream<Path> walk = Files.walk(tree)) {
      before =
          walk.filter(Files::isRegularFile)
              .filter(path -> !path.startsWith(tree.resolve(".hodos")))
              .map(path -> path + " " + path.toFile().length() + " " + path.toFile().lastModified())
              .sorted()
              .toList();
    }

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(new StringWriter()))
            .execute("advise", tree.toString());

    assertThat(exit).isZero();
    List<String> after;
    try (Stream<Path> walk = Files.walk(tree)) {
      after =
          walk.filter(Files::isRegularFile)
              .filter(path -> !path.startsWith(tree.resolve(".hodos")))
              .map(path -> path + " " + path.toFile().length() + " " + path.toFile().lastModified())
              .sorted()
              .toList();
    }
    assertThat(after).isEqualTo(before);
  }

  @Test
  void formatJsonPrintsTheRecommendationsAsOneJsonDocument()
      throws IOException, URISyntaxException {
    Path tree = new TestTreeBuilder(root).stand("advise");
    StringWriter out = new StringWriter();

    Hodos.commandLine()
        .setOut(new PrintWriter(out))
        .execute("advise", tree.toString(), "--format", "json");

    assertThat(out.toString())
        .startsWith("{\n  \"recommendations\" : [ {\n    \"kind\" : \"flatten-index\",");
  }

  @Test
  void formatSarifOfCommandReportingNoFindingsExitsTwoNamingTheFormat() {
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("advise", root.toString(), "--format", "sarif");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).startsWith("--format sarif reports findings: hodos check,");
  }

  @Test
  void findingsFrozenInTheBaselineAreStillAdvisedForThePageAndTheRequirement()
      throws IOException, URISyntaxException {
    Path tree = new TestTreeBuilder(root).stand("advise");
    StringWriter out = new StringWriter();
    Hodos.commandLine()
        .setOut(new PrintWriter(new StringWriter()))
        .execute("check", tree.toString(), "--freeze");

    Hodos.commandLine().setOut(new PrintWriter(out)).execute("advise", tree.toString());

    assertThat(out.toString())
        .contains("\n- split-node: `openspec/specs/orders/spec.md`\n")
        .contains(
            "\n- split-node: `orders#requirement:an-order-is-placed`\n"
                + "  change: divide `orders#requirement:an-order-is-placed` at its sentences"
                + " opening `Its total is fixed …`\n");
  }

  @Test
  void gateNoticeIsSaidOnStandardError() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "roots: [missing.md]\n");
    Files.writeString(root.resolve("README.md"), "# Readme\n");
    StringWriter err = new StringWriter();

    Hodos.commandLine()
        .setOut(new PrintWriter(new StringWriter()))
        .setErr(new PrintWriter(err))
        .execute("advise", root.toString());

    assertThat(err.toString()).contains("root `missing.md` matches no document of the tree\n");
  }

  @Test
  void directoryThatDoesNotExistExitsTwo() {
    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(new StringWriter()))
            .execute("advise", root.resolve("missing").toString());

    assertThat(exit).isEqualTo(2);
  }

  @Test
  void aSecondAdviseOverAnUnchangedTreePrintsTheSameAdvice()
      throws IOException, URISyntaxException {
    Path tree = new TestTreeBuilder(root).stand("advise");
    StringWriter first = new StringWriter();
    StringWriter second = new StringWriter();
    Hodos.commandLine().setOut(new PrintWriter(first)).execute("advise", tree.toString());

    Hodos.commandLine().setOut(new PrintWriter(second)).execute("advise", tree.toString());

    assertThat(second.toString()).contains("flatten-index").isEqualTo(first.toString());
    try (Stream<Path> entries = Files.list(tree.resolve(".hodos/cache"))) {
      assertThat(entries.map(entry -> entry.getFileName().toString()))
          .filteredOn(name -> name.matches("[0-9a-f]{64}"))
          .hasSize(2);
    }
  }

  @Test
  void adviceIsComputedAgainWhileLeakIsReported() throws IOException, URISyntaxException {
    Path tree = new TestTreeBuilder(root).stand("advise");
    Files.writeString(tree.resolve("leak-terms.local.txt"), "orders\n");
    StringWriter uncached = new StringWriter();
    StringWriter cached = new StringWriter();
    Hodos.commandLine()
        .setOut(new PrintWriter(uncached))
        .execute("advise", "--no-cache", tree.toString());

    Hodos.commandLine().setOut(new PrintWriter(cached)).execute("advise", tree.toString());

    assertThat(cached.toString()).contains("flatten-index").isEqualTo(uncached.toString());
    assertThat(tree.resolve(".hodos/cache")).doesNotExist();
  }
}
