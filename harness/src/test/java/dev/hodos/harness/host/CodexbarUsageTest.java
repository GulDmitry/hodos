package dev.hodos.harness.host;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakePrograms;
import dev.hodos.harness.port.Outcome;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CodexbarUsageTest {

  @Test
  void whenCodexbarExitsZeroThenItsJsonIsTheReportAndItWasAskedForTheClaudeProvider() {
    FakePrograms programs = new FakePrograms(new Outcome(0, "[{}]", "", false));

    Optional<String> report = new CodexbarUsage(programs, Path.of(".")).report();

    assertThat(report).contains("[{}]");
    assertThat(programs.ran().getFirst().command())
        .containsSequence("codexbar", "usage", "--provider", "claude");
  }

  @ParameterizedTest
  @CsvSource({"1,false", "0,true"})
  void whenCodexbarFailsOrIsStoppedThenThereIsNoReport(int exit, boolean stopped) {
    FakePrograms programs = new FakePrograms(new Outcome(exit, "[{}]", "", stopped));

    assertThat(new CodexbarUsage(programs, Path.of(".")).report()).isEmpty();
  }
}
