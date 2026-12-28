package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.InstantSource;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;
import picocli.CommandLine.Command;

class HelpGroupsTest {

  @Test
  void rootHelpListsEachCommandOnceUnderItsGroupHeading() {
    String help = new TestRunBuilder().run("--help").out();

    HelpGroups.groups()
        .forEach((heading, names) -> {
          assertThat(help).contains("\n" + heading + ":\n");
          names.forEach(name ->
              assertThat(Pattern.compile("(?m)^  " + name + " ").matcher(help).results())
                  .hasSize(1));
        });
  }

  @Test
  void aCommandInNoGroupRefusesTheCommandLineToBuild() {
    @Command(name = "stray")
    class Stray {}

    CommandLine root =
        new CommandLine(new HodosCommand(InstantSource.fixed(Instant.EPOCH), Map.of()));
    root.addSubcommand(new Stray());

    assertThatThrownBy(() -> HelpGroups.install(root))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("stray");
  }

  @Test
  void rootHelpRowOfRouteEndsAtItsFirstSentence() {
    String help = new TestRunBuilder().run("--help").out();

    assertThat(help).contains("route         Ranks the capabilities a task touches: governs globs");
    assertThat(help).doesNotContain("Call it first with the task in your own words");
  }

  @Test
  void routeHelpPrintsTheWholeDescription() {
    assertThat(new TestRunBuilder().run("route", "--help").out().replaceAll("\\s+", " "))
        .contains("Call it first with the task in your own words");
  }

  @Test
  void rootHelpEndsWithExamplesExitCodesAndTheDocumentationLink() {
    String help = new TestRunBuilder().run("--help").out();

    assertThat(help)
        .contains("hodos check .", "hodos mcp --tree .")
        .contains("Exit codes:", "0  ", "1  ", "2  ")
        .contains("Documentation: https://");
  }

  @Test
  void checkHelpListsNoVersionOption() {
    assertThat(new TestRunBuilder().run("check", "--help").out())
        .doesNotContain("--version")
        .contains("--help");
  }

  @Test
  void rootHelpListsRouteSearchAndOpenEachWithOneExampleCall() {
    String help = new TestRunBuilder().run("--help").out();

    assertThat(help)
        .contains("hodos route \"fix the links of check/src/LinksGate.java\"")
        .contains("hodos search \"continuation id\" --kind requirement")
        .contains("hodos open 'index#requirement:open-returns-one-to-five-nodes-verbatim'");
  }
}
