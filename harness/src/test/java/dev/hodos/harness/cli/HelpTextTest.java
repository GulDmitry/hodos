package dev.hodos.harness.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import picocli.CommandLine.Help.Ansi;

class HelpTextTest {

  @Test
  void whenTheHelpIsRenderedAt120ColumnsThenNoLinePassesItAndEveryOptionIsPresent() {
    String text = new HelpText(Map.of()).text(Ansi.OFF);

    assertThat(text.lines()).allSatisfy(line -> assertThat(line.length()).isLessThanOrEqualTo(120));
    assertThat(text)
        .contains("--pace", "--slots", "--free-slots", "--handoff", "--gate", "--commit-gate")
        .contains("--done", "--context", "--tick", "--may-launch", "--spawn", "--reports")
        .contains("--issues", "--limits", "--refused", "--version", "--completion")
        .contains("--squash", "--measure");
  }

  @Test
  void whenTheTerminalIs80ColumnsThenFoldedDescriptionIndentsUnderItsOwnColumn() {
    String text = new HelpText(Map.of("COLUMNS", "80")).text(Ansi.OFF);

    assertThat(text)
        .contains(
            "  todo     sessions back to back over the backlog (backlog/, the `backlog`\n"
                + "           skill)");
  }

  @Test
  void whenTheTerminalIs80ColumnsThenNoLinePassesItAndOptionDescriptionsStartAtOneColumn() {
    String text = new HelpText(Map.of("COLUMNS", "80")).text(Ansi.OFF);

    assertThat(text.lines()).allSatisfy(line -> assertThat(line.length()).isLessThanOrEqualTo(80));
    assertThat(text)
        .contains("  --version                       prints the version and exits 0")
        .contains("  -p, --pace [pace]               prints or sets a running loop's pace");
  }

  @Test
  void whenColumnsIsNoNumberThenTheWidthIs120() {
    String text = new HelpText(Map.of("COLUMNS", "wide")).text(Ansi.OFF);

    assertThat(text).isEqualTo(new HelpText(Map.of()).text(Ansi.OFF));
  }
}
