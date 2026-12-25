package dev.hodos.harness.budget;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeMachine;
import dev.hodos.harness.fake.FakeUsage;
import dev.hodos.harness.fake.TestCodexbarBuilder;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LimitsTest {

  private final String onBattery =
      "Now drawing from 'Battery Power'\n -InternalBattery-0 (id=1)\t20%; discharging; 1:00 left";

  @TempDir Path repository;
  private final StringWriter terminal = new StringWriter();

  @Test
  void whenStartOpensABudgetThenTheBaselineIsTheWeeklyUsedReadNowAndTheRefusedMarkGoes()
      throws Exception {
    Context context =
        new TestContextBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .usage(
                        new FakeUsage(
                            Optional.of(new TestCodexbarBuilder().weekly("39.5").build())))
                    .build())
            .build(terminal);
    context.state().write("refused", "limit reached\n");

    Verdict verdict = new Limits(context).run(LimitsMode.START, "5");

    assertThat(verdict.lines())
        .containsExactly(
            "session used 10% (in 2h) | weekly used 39.5%, left 60.5% (in 7d)"
                + " | updated 2026-01-05T07:55:00Z",
            "budget opened: 5 points from weekly used 39.5% (stop at 44.5%)");
    assertThat(Files.readString(repository.resolve("local/loop/budget.json")))
        .isEqualTo(
            "{\"baseline\":39.5,\"budget\":5.0,\"resetsAt\":\"2026-01-12T00:00:00Z\","
                + "\"since\":\"2026-01-05T07:55:00Z\"}\n");
    assertThat(repository.resolve("local/loop/refused")).doesNotExist();
  }

  @Test
  void whenAddRunsThenTheBudgetRisesAndTheBaselineStays() {
    Context context =
        new TestContextBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .usage(new FakeUsage(Optional.of(new TestCodexbarBuilder().build())))
                    .build())
            .build(terminal);
    context.state().write("budget.json", "{\"baseline\": 30, \"budget\": 5, \"since\": \"s\"}");

    Verdict verdict = new Limits(context).run(LimitsMode.ADD, "3");

    assertThat(verdict.lines())
        .last()
        .isEqualTo("budget raised to 8 points from weekly used 30% (stop at 38%)");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "UNTIL         | 99 | \"budget\":59.5,\"until\":true,\"resetsAt\"",
        "UNTIL_RESET   | '' | \"until\":true,\"endsAt\":\"2026-01-12T00:00:00Z\"",
        "UNTIL_REFUSED | '' | {\"refused-mode\":true,\"baseline\":39.5,\"budget\":0,"
      })
  void whenAnUntilBudgetOpensThenItsFloorResetOrRefusedModeIsKept(
      LimitsMode mode, String argument, String kept) throws Exception {
    Context context =
        new TestContextBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .usage(
                        new FakeUsage(
                            Optional.of(new TestCodexbarBuilder().weekly("39.5").build())))
                    .build())
            .build(terminal);

    Verdict verdict = new Limits(context).run(mode, argument);

    assertThat(verdict.exit()).isZero();
    assertThat(Files.readString(repository.resolve("local/loop/budget.json"))).contains(kept);
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "37 | {\"baseline\": 30, \"budget\": 5} | STOP-BUDGET: budget spent",
        "98 | {\"baseline\": 30, \"budget\": 80, \"resetsAt\": \"2026-01-12T00:00:00Z\"}"
            + " | STOP-WEEKLY: weekly left 2% <= 2%",
        "40 | {\"baseline\": 30, \"budget\": 70, \"until\": true,"
            + " \"endsAt\": \"2026-01-05T07:00:00Z\"}"
            + " | STOP-RESET: now 2026-01-05T08:00:00Z >= weekly reset 2026-01-05T07:00:00Z",
        "40 | {\"refused-mode\": true, \"baseline\": 30, \"budget\": 0}"
            + " | STOP-REFUSED: limit reached"
      })
  void whenBudgetFindsItSpentAtTheFloorPastTheResetOrRefusedThenExit4WithItsStopWord(
      String weeklyUsed, String budget, String stop) {
    Context context =
        new TestContextBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .usage(
                        new FakeUsage(
                            Optional.of(new TestCodexbarBuilder().weekly(weeklyUsed).build())))
                    .build())
            .build(terminal);
    context.state().write("budget.json", budget);
    context.state().write("refused", "limit reached\n");

    Verdict verdict = new Limits(context).run(LimitsMode.BUDGET, "");

    assertThat(verdict.exit()).isEqualTo(4);
    assertThat(verdict.lines()).last().isEqualTo(stop);
  }

  @Test
  void whenTheSessionWindowHasAtMost5PercentLeftThenExit3AndTheReset() {
    Context context =
        new TestContextBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .usage(
                        new FakeUsage(Optional.of(new TestCodexbarBuilder().session("95").build())))
                    .build())
            .build(terminal);
    context
        .state()
        .write(
            "budget.json",
            "{\"baseline\": 30, \"budget\": 20, \"resetsAt\": \"2026-01-12T00:00:00Z\"}");

    Verdict verdict = new Limits(context).run(LimitsMode.BUDGET, "");

    assertThat(verdict.exit()).isEqualTo(3);
    assertThat(verdict.lines())
        .last()
        .isEqualTo("STOP-SESSION: session left 5% <= 5%; resets 2026-01-05T10:00:00Z (in 2h)");
  }

  @Test
  void whenOnBatteryAtItsFloorThenBudgetExits4() {
    Context context =
        new TestContextBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .usage(new FakeUsage(Optional.of(new TestCodexbarBuilder().build())))
                    .machine(
                        new FakeMachine(
                            new FakeMachine.Readings(onBattery, "", Long.MAX_VALUE, List.of())))
                    .build())
            .build(terminal);
    context
        .state()
        .write(
            "budget.json",
            "{\"baseline\": 30, \"budget\": 20, \"resetsAt\": \"2026-01-12T00:00:00Z\"}");

    Verdict verdict = new Limits(context).run(LimitsMode.BUDGET, "");

    assertThat(verdict.exit()).isEqualTo(4);
    assertThat(verdict.lines())
        .last()
        .isEqualTo("STOP-BATTERY: battery 20% <= 20% on battery power");
  }

  @Test
  void whenBatteryRunsThenItReadsNoUsageAndExits4AtTheFloor() {
    Context context =
        new TestContextBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .machine(
                        new FakeMachine(
                            new FakeMachine.Readings(onBattery, "", Long.MAX_VALUE, List.of())))
                    .build())
            .build(terminal);

    Verdict verdict = new Limits(context).run(LimitsMode.BATTERY, "");

    assertThat(verdict.exit()).isEqualTo(4);
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "REPORT | ''   | hodos-loop --limits: codexbar failed",
        "START  | five | hodos-loop --limits: --start needs a number, got 'five'",
        "BUDGET | ''   | hodos-loop --limits: codexbar failed"
      })
  void whenTheUsageCannotBeReadOrTheNumberIsWrongThenExit2(
      LimitsMode mode, String argument, String line) {
    Context context = new TestContextBuilder(repository).build(terminal);

    Verdict verdict = new Limits(context).run(mode, argument);

    assertThat(verdict).isEqualTo(new Verdict(List.of(line), 2));
  }
}
