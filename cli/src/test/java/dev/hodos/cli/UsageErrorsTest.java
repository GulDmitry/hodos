package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UsageErrorsTest {

  @Test
  void misspeltOptionPrintsMessageSuggestionAndHelpHintOnly() {
    String[] lines = new TestRunBuilder().run("check", "--fromat", "json").err().split("\n");

    assertThat(lines).hasSize(3);
    assertThat(lines[1]).contains("--format");
    assertThat(lines[2]).isEqualTo("Try `hodos check --help`.");
  }

  @Test
  void missingDirectoryPrintsTheErrorAndTheHelpHintAlone() {
    String[] lines = new TestRunBuilder().run("check", "/nonexistent-hodos-tree").err().split("\n");

    assertThat(lines).hasSize(2);
    assertThat(lines[0]).contains("/nonexistent-hodos-tree");
    assertThat(lines[1]).isEqualTo("Try `hodos check --help`.");
  }

  @Test
  void invalidFormatListsTheCandidatesInLowerCase() {
    assertThat(new TestRunBuilder().run("check", "--format", "xml").err())
        .contains("human, json, sarif");
  }

  @Test
  void misspeltCommandNamesTheNearestCommand() {
    assertThat(new TestRunBuilder().run("chek").err()).contains("Did you mean check?");
  }

  @Test
  void farOffOptionGetsNoSuggestion() {
    assertThat(new TestRunBuilder().run("check", "--zzzzzzzz").err())
        .doesNotContain("Did you mean");
  }

  @Test
  void usageErrorExitsTwoAndPrintsNothingOnStandardOutput() {
    TestRunBuilder run = new TestRunBuilder().run("check", "--fromat");

    assertThat(run.exit()).isEqualTo(2);
    assertThat(run.out()).isEmpty();
  }
}
