package dev.hodos.harness.budget;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeUsage;
import dev.hodos.harness.fake.TestCodexbarBuilder;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import picocli.CommandLine;

class LimitsVerbTest {

  @TempDir private Path repository;

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "--start | 5  | budget opened: 5 points from weekly used 37% (stop at 42%)",
        "--until | 50 | budget opened: until weekly used 50% (13 points from 37%)"
      })
  void whenOneNumberedFlagIsGivenThenItsModeRunsWithThatNumber(
      String flag, String number, String printed) {
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .usage(new FakeUsage(Optional.of(new TestCodexbarBuilder().build())))
                    .build());

    int exit = new CommandLine(new LimitsVerb(loop.build())).execute(flag, number);

    assertThat(exit).isZero();
    assertThat(loop.terminal()).contains(printed);
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "--until-reset   | budget opened: until the weekly reset 2026-01-12T00:00:00Z"
            + " (63 points from 37%)",
        "--until-refused | budget opened: until the model refuses (weekly used 37%, no percent"
            + " limit)",
        "--battery       | battery above its floor or on AC"
      })
  void whenOneFlagWithoutNumberIsGivenThenItsModeRuns(String flag, String printed) {
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .usage(new FakeUsage(Optional.of(new TestCodexbarBuilder().build())))
                    .build());

    int exit = new CommandLine(new LimitsVerb(loop.build())).execute(flag);

    assertThat(exit).isZero();
    assertThat(loop.terminal()).contains(printed);
  }

  @Test
  void whenNoFlagIsGivenThenTheUsageIsReported() {
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .usage(new FakeUsage(Optional.of(new TestCodexbarBuilder().build())))
                    .build());

    int exit = new CommandLine(new LimitsVerb(loop.build())).execute();

    assertThat(exit).isZero();
    assertThat(loop.terminal())
        .contains(
            "session used 10% (in 2h) | weekly used 37%, left 63% (in 7d)"
                + " | updated 2026-01-05T07:55:00Z");
  }

  @Test
  void whenAddIsGivenThenTheOpenBudgetRises() throws IOException {
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .state("budget.json", "{\"baseline\": 30, \"budget\": 5}")
            .ports(
                new TestPortsBuilder()
                    .usage(new FakeUsage(Optional.of(new TestCodexbarBuilder().build())))
                    .build());

    int exit = new CommandLine(new LimitsVerb(loop.build())).execute("--add", "2");

    assertThat(exit).isZero();
    assertThat(loop.terminal())
        .contains("budget raised to 7 points from weekly used 30% (stop at 37%)");
  }

  @Test
  void whenBudgetIsGivenThenTheOpenBudgetIsCheckedAgainstTheWeeklyUsage() throws IOException {
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .state("budget.json", "{\"baseline\": 30, \"budget\": 5}")
            .ports(
                new TestPortsBuilder()
                    .usage(new FakeUsage(Optional.of(new TestCodexbarBuilder().build())))
                    .build());

    int exit = new CommandLine(new LimitsVerb(loop.build())).execute("--budget");

    assertThat(exit).isEqualTo(4);
    assertThat(loop.terminal()).contains("STOP-BUDGET: budget spent");
  }
}
