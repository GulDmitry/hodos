package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.PrintWriter;
import java.io.StringWriter;
import org.junit.jupiter.api.Test;

class HelpOptionsTest {

  @Test
  void rootHelpListsTheVersionOption() {
    assertThat(new TestRunBuilder().run("--help").out()).contains("--version");
  }

  @Test
  void noArgumentPrintsTheRootHelpOnStandardOutputAndExitsZero() {
    StringWriter out = new StringWriter();

    int exit = Hodos.commandLine().setOut(new PrintWriter(out)).execute();

    assertThat(exit).isZero();
    assertThat(out.toString()).isEqualTo(new TestRunBuilder().run("--help").out());
  }

  @Test
  void helpCommandPrintsWhatTheCommandHelpOptionPrints() {
    assertThat(new TestRunBuilder().run("help", "check").out())
        .isEqualTo(new TestRunBuilder().run("check", "--help").out());
  }

  @Test
  void checkSynopsisShowsTheDirectoryOptional() {
    assertThat(new TestRunBuilder().run("check", "--help").out()).contains("[<directory>]");
  }

  @Test
  void whenColourIsAlwaysThenAnOptionNameInTheHelpCarriesOneStyleEscape() {
    String help = new TestRunBuilder().run("--color", "always", "--help").out();

    assertThat(help).containsPattern("\u001b\\[(?:1|3\\d|4\\d)[;m][^\\n]*--color");
  }

  @Test
  void whenColourIsNeverThenTheHelpHoldsNoEscape() {
    assertThat(new TestRunBuilder().run("--color", "never", "--help").out())
        .doesNotContain("\u001b");
  }
}
