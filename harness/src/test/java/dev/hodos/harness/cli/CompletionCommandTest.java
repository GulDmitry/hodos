package dev.hodos.harness.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CompletionCommandTest {

  @TempDir private Path repository;
  private final StringWriter out = new StringWriter();
  private final StringWriter err = new StringWriter();

  @Test
  void whenTheBashScriptIsSourcedAndItsFirstLetterIsCompletedThenTheReplyIsTodo() throws Exception {
    int exit =
        new TestLoopCommandBuilder(repository, out, err).build().execute("--completion", "bash");
    Path script = Files.writeString(repository.resolve("complete.bash"), out.toString());

    Process bash =
        new ProcessBuilder(
                "/bin/bash",
                "-c",
                "source '"
                    + script
                    + "'; COMP_WORDS=(hodos-loop t); COMP_CWORD=1; COMP_LINE='hodos-loop t';"
                    + " COMP_POINT=${#COMP_LINE}; _complete_hodos-loop; echo \"${COMPREPLY[*]}\"")
            .redirectErrorStream(true)
            .start();
    String reply = new String(bash.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();

    assertThat(bash.waitFor(30, TimeUnit.SECONDS)).isTrue();
    assertThat(exit).isZero();
    assertThat(reply).isEqualTo("todo");
  }

  @Test
  void whenTheZshScriptIsPrintedThenItLoadsBashCompletionFirst() throws Exception {
    new TestLoopCommandBuilder(repository, out, err).build().execute("--completion", "zsh");

    assertThat(out.toString()).startsWith("autoload -U +X compinit").contains("bashcompinit");
  }

  @Test
  void whenTheShellIsUnknownThenTheErrorNamesItAndExit2() throws Exception {
    int exit =
        new TestLoopCommandBuilder(repository, out, err).build().execute("--completion", "fish");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("fish").contains("Try `hodos-loop --help`.");
  }
}
