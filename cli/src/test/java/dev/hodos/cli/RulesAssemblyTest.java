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

class RulesAssemblyTest {

  @TempDir private Path root;

  @Test
  void openChangeBreaksTheShapeHodosHoldsItsOwnTreeTo() throws IOException {
    Path tree = new TestTreeBuilder(root).own("openspec/rules");
    Files.writeString(tree.resolve("hodos.yml"), "rules: [openspec/rules/*.ttl]\n");
    Path change = Files.createDirectories(tree.resolve("openspec/changes/add-note"));
    Files.writeString(change.resolve("proposal.md"), "# add-note: an order holds a note\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "rules", tree.toString());

    assertThat(exit).isEqualTo(1);
    assertThat(out.toString())
        .contains("change `openspec/changes#change:add-note` breaks shape `own:ChangeIsArchived`");
  }
}
