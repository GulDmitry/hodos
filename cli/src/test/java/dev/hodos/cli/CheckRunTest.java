package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.contentOf;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class CheckRunTest {

  @TempDir private Path root;

  @Test
  void formatSarifPrintsOneLogHoldingTheBrokenLinkAsResult() throws IOException {
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", "--format", "sarif", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString())
        .startsWith("{\n  \"$schema\" : \"https://docs.oasis-open.org/sarif/")
        .contains(
            "\"ruleId\" : \"links\"",
            "\"text\" : \"link `missing.md` reaches no file\"",
            "\"uri\" : \"README.md\"",
            "\"startLine\" : 1",
            "\"id\" : \"navigability\"");
  }

  @Test
  void fixedAdvisoryFindingAfterFreezeLeavesNoStaleEntryAndExitIsZero() throws IOException {
    Files.writeString(root.resolve("README.md"), "[details](a.md)\n[details](b.md)\n");
    Files.writeString(root.resolve("a.md"), "# A\n");
    Files.writeString(root.resolve("b.md"), "# B\n");
    Hodos.commandLine().execute("check", "--freeze", root.toString());
    Files.writeString(root.resolve("README.md"), "[a](a.md)\n[b](b.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void advisoryFindingBesideBrokenLinkBothPrintedAndExitIsOne() throws IOException {
    Files.writeString(
        root.resolve("README.md"), "[details](a.md)\n[details](b.md)\n[gone](missing.md)\n");
    Files.writeString(root.resolve("a.md"), "# A\n");
    Files.writeString(root.resolve("b.md"), "# B\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "README.md:1: link text `details` leads to 2 files on one page: `a.md`, `b.md`"
                + " [navigability, advisory]",
            "README.md:3: link `missing.md` reaches no file [links]");
  }

  @Test
  void everyFileOfPlantedTreeIsNeededForItsFinding() throws IOException, URISyntaxException {
    Path stand = Path.of(Objects.requireNonNull(getClass().getResource("/.stand")).toURI());
    List<Path> trees;
    try (Stream<Path> walk = Files.walk(stand)) {
      trees =
          walk.filter(Files::isRegularFile)
              .map(stand::relativize)
              .filter(file -> file.getNameCount() > 2 && !file.endsWith("expected.txt"))
              .filter(
                  file -> stand.resolve(file.subpath(0, 2) + "/expected.txt").toFile().length() > 0)
              .map(file ->
                  new TestTreeBuilder(root.resolve(file.toString()))
                      .standWithout(
                          file.subpath(0, 2).toString(),
                          file.subpath(2, file.getNameCount()).toString()))
              .toList();
    }

    assertThat(trees)
        .filteredOn(tree -> {
          StringWriter out = new StringWriter();
          Path file = root.relativize(tree);
          Hodos.commandLine()
              .setOut(new PrintWriter(out))
              .execute("check", file.getName(0).toString(), tree.toString());
          return out.toString()
              .equals(contentOf(stand.resolve(file.subpath(0, 2) + "/expected.txt").toFile()));
        })
        .filteredOn(tree -> {
          Path file = root.relativize(tree);
          Path whole =
              new TestTreeBuilder(tree.resolveSibling(file.getFileName() + "~"))
                  .standWithout(file.subpath(0, 2).toString(), "expected.txt");
          return Hodos.commandLine().execute("check", file.getName(0).toString(), tree.toString())
              == Hodos.commandLine().execute("check", file.getName(0).toString(), whole.toString());
        })
        .isEmpty();
  }
}
