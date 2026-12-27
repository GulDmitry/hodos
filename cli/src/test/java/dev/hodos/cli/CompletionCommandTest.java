package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.process.Program;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CompletionCommandTest {

  @TempDir private Path folder;

  @Test
  void bashScriptHoldsTheGatesUnderCheckAndPassesBashSyntaxCheck() throws IOException {
    String script = new TestRunBuilder().run("completion", "bash").out();
    Path file = Files.writeString(folder.resolve("hodos.bash"), script);

    Program.Run syntax =
        Program.command(List.of("bash", "-n", file.toString()), Duration.ofMinutes(1))
            .run(folder, List.of())
            .orElseThrow();

    assertThat(script).contains("links", "reachable", "complete -F _complete_hodos");
    assertThat(syntax.output() + syntax.error()).isEmpty();
    assertThat(syntax.exit()).isZero();
  }

  @Test
  void zshScriptLoadsBashCompletionThenHoldsTheBashScript() {
    String bash = new TestRunBuilder().run("completion", "bash").out();
    String zsh = new TestRunBuilder().run("completion", "zsh").out();

    assertThat(zsh).contains("bashcompinit").endsWith(bash);
  }

  @Test
  void anUnknownShellExitsTwoNamingBashAndZsh() {
    TestRunBuilder run = new TestRunBuilder().run("completion", "fish");

    assertThat(run.exit()).isEqualTo(2);
    assertThat(run.err()).contains("bash, zsh");
  }

  @Test
  void theDistributionsScriptsEqualWhatHodosCompletionPrints() throws IOException {
    Path built = Path.of(System.getProperty("hodos.completions"));

    assertThat(Files.readString(built.resolve("hodos.bash")))
        .isEqualTo(new TestRunBuilder().run("completion", "bash").out());
    assertThat(Files.readString(built.resolve("hodos.zsh")))
        .isEqualTo(new TestRunBuilder().run("completion", "zsh").out());
  }

  @Test
  void completionIsListedInTheRootHelp() {
    assertThat(new TestRunBuilder().run("--help").out()).contains("completion");
  }
}
