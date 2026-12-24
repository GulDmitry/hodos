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

class CheckRunTest {

  @TempDir private Path root;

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
}
