package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReviewCommandTest {

  @TempDir private Path root;

  @Test
  void pagePastItsBudgetWithTwoPartsApartIsPrintedWithItsSplitNodeBesideAndExitsOne()
      throws IOException, URISyntaxException {
    Path tree = new TestTreeBuilder(root).stand("advise");
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .setErr(new PrintWriter(new StringWriter()))
            .execute("review", tree.toString());

    assertThat(exit).isEqualTo(1);
    assertThat(out.toString())
        .contains(
            "\nopenspec/specs/orders/spec.md:1: page `openspec/specs/orders/spec.md`"
                + " holds 18 lines, over its budget of 12 [size]\n"
                + "  advice: split-node `openspec/specs/orders/spec.md`: move the parts of");
  }

  @Test
  void baselineThatIsNoJsonExitsTwoNamingTheFile() throws IOException {
    Files.writeString(root.resolve("README.md"), "# Readme\n");
    Files.writeString(root.resolve("hodos-baseline.json"), "not json");
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(new StringWriter()))
            .setErr(new PrintWriter(err))
            .execute("review", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("hodos-baseline.json: ");
  }
}
