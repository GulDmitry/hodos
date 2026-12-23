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

class CheckLinksCommandTest {

  @TempDir private Path root;

  @Test
  void aTreeWhoseLinksAllResolveExitsZeroAndPrintsNothing() throws IOException {
    Files.createDirectories(root.resolve("specs"));
    Files.writeString(root.resolve("README.md"), "# hodos\n\n[check](specs/check.md#purpose)\n");
    Files.writeString(root.resolve("specs/check.md"), "## Purpose\n\n[home](../README.md#hodos)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void aBrokenLinkExitsOneAndIsPrintedAsPathLineMessageAndGate() throws IOException {
    Files.writeString(
        root.resolve("README.md"), "# hodos\n\n[check](specs/check.md)\n\n[top](#install)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "README.md:3: link `specs/check.md` reaches no file [links]",
            "README.md:5: link `#install` reaches no heading `install` in README.md [links]");
  }

  @Test
  void aLinkToMissingHeadingIsPrintedNamingTheDocumentItMisses() throws IOException {
    Files.createDirectories(root.resolve("docs/rules"));
    Files.writeString(
        root.resolve("docs/README.md"), "# Docs\n\n[style](rules/style.md#Comments)\n");
    Files.writeString(root.resolve("docs/rules/style.md"), "## Comments\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "docs/README.md:3: link `rules/style.md#Comments` reaches no heading `Comments` in"
                + " docs/rules/style.md [links]");
  }

  @Test
  void aLinkToAnExplicitAnchorOfAnotherPageIsNotReported() throws IOException {
    Files.createDirectories(root.resolve("docs"));
    Files.writeString(root.resolve("docs/install.md"), "Run it.\n\n<a id=\"install\"></a>\n");
    Files.writeString(root.resolve("README.md"), "[install](docs/install.md#install)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void anIdInsideFencedBlockIsNoAnchorAndTheLinkToItIsReported() throws IOException {
    Files.createDirectories(root.resolve("docs"));
    Files.writeString(
        root.resolve("docs/install.md"), "Write:\n\n```\n<a id=\"install\"></a>\n```\n");
    Files.writeString(root.resolve("README.md"), "[install](docs/install.md#install)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "README.md:1: link `docs/install.md#install` reaches no heading `install` in"
                + " docs/install.md [links]");
  }

  @Test
  void aDestinationNoReaderCanFollowIsPrinted() throws IOException {
    Files.writeString(root.resolve("README.md"), "[read](<read me.md>)\n");
    Files.writeString(root.resolve("read me.md"), "");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "README.md:1: link `read me.md` is not a link a reader can follow [links]");
  }

  @Test
  void brokenLinksAreListedByPageThenLine() throws IOException {
    Files.writeString(root.resolve("a.md"), "[x](x.md)\n\n\n[y](y.md)\n");
    Files.writeString(root.resolve("b.md"), "# B\n[z](z.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "a.md:1: link `x.md` reaches no file [links]",
            "a.md:4: link `y.md` reaches no file [links]",
            "b.md:2: link `z.md` reaches no file [links]");
  }

  @Test
  void aDirectoryThatDoesNotExistExitsTwoAndIsNamed() {
    StringWriter err = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setErr(new PrintWriter(err));

    int exit = hodos.execute("check", "links", root.resolve("missing").toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("No directory to read: " + root.resolve("missing"));
  }

  @Test
  void aCommandWithoutGateExitsTwoAndListsTheGates() {
    StringWriter err = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setErr(new PrintWriter(err));

    int exit = hodos.execute("check");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("links", "Every relative link and anchor resolves.");
  }

  @Test
  void theVersionOutsidePackagedJarIsNamedDevelopment() {
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("--version");

    assertThat(exit).isZero();
    assertThat(out.toString()).isEqualToIgnoringNewLines("development");
  }
}
