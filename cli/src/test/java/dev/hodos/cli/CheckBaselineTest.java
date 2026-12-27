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

class CheckBaselineTest {

  @TempDir private Path root;

  @Test
  void frozenFindingThreeLinesLowerIsLeftOutAndExitIsZero() throws IOException {
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
    Hodos.commandLine().execute("check", "--freeze", root.toString());
    Files.writeString(root.resolve("README.md"), "# hodos\n\nThe tree.\n[gone](missing.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void findingTheBaselineLacksIsTheOnlyOneReportedAndExitIsOne() throws IOException {
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
    Hodos.commandLine().execute("check", "--freeze", root.toString());
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n[new](other.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly("README.md:2: link `other.md` reaches no file [links]");
  }

  @Test
  void fixedStoredFindingGivesOneStaleBaselineNamingItsEntry() throws IOException {
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
    Hodos.commandLine().execute("check", "--freeze", root.toString());
    Files.writeString(root.resolve("missing.md"), "[home](README.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "README.md:1: entry of gate `links` matches no finding: link `missing.md` reaches no"
                + " file [baseline]");
  }

  @Test
  void freezeTwiceOverUnchangedTreeWritesEqualBytes() throws IOException {
    Files.writeString(root.resolve("README.md"), "[b](b.md)\n[a](a.md)\n");
    Files.writeString(root.resolve("notes.md"), "# Notes\n");
    Hodos.commandLine().execute("check", "--freeze", root.toString());
    byte[] first = Files.readAllBytes(root.resolve("hodos-baseline.json"));

    int exit = Hodos.commandLine().execute("check", "--freeze", root.toString());

    assertThat(exit).isZero();
    assertThat(root.resolve("hodos-baseline.json")).hasBinaryContent(first);
  }
}
