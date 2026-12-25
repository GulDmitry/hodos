package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CompletionCommandTest {

  @TempDir private Path folder;

  @Test
  void bashScriptHoldsTheGatesUnderCheckAndPassesBashSyntaxCheck()
      throws IOException, InterruptedException {
    String script = new TestRunBuilder().run("completion", "bash").out();
    Path file = Files.writeString(folder.resolve("hodos.bash"), script);

    Process syntax =
        new ProcessBuilder("bash", "-n", file.toString()).redirectErrorStream(true).start();

    assertThat(script).contains("links", "reachable", "complete -F _complete_hodos");
    assertThat(new String(syntax.getInputStream().readAllBytes(), StandardCharsets.UTF_8))
        .isEmpty();
    assertThat(syntax.waitFor()).isZero();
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
