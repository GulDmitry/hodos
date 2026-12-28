package dev.hodos.harness.budget;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeUsage;
import dev.hodos.harness.fake.TestCodexbarBuilder;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.seam.BudgetReading;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WeeklyBudgetTest {

  @TempDir private Path repository;
  private final StringWriter terminal = new StringWriter();

  // The file and the line are the installed script's, so an open budget moves as a copy.
  @Test
  void whenTheInstalledScriptsBudgetFileIsReadThenTheBudgetLineIsTheOneItPrinted() {
    Context context =
        new TestContextBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .usage(
                        new FakeUsage(
                            Optional.of(new TestCodexbarBuilder().weekly("39.5").build())))
                    .build())
            .build(terminal);
    context
        .state()
        .write(
            "budget.json",
            "{\"baseline\": 37, \"budget\": 5, \"resetsAt\": \"2026-01-12T00:00:00Z\","
                + " \"since\": \"2026-01-04T09:00:00Z\"}");

    BudgetReading reading = new WeeklyBudget(context).read();

    assertThat(reading)
        .isEqualTo(
            new BudgetReading(
                "budget 5: spent 2.5, left 2.5 (opened at weekly 37%, 2026-01-04T09:00:00Z)", 0));
  }

  @Test
  void whenNoBudgetIsOpenThenTheReadingIsTheReasonAndExit2() {
    Context context =
        new TestContextBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .usage(new FakeUsage(Optional.of(new TestCodexbarBuilder().build())))
                    .build())
            .build(terminal);

    BudgetReading reading = new WeeklyBudget(context).read();

    assertThat(reading)
        .isEqualTo(new BudgetReading("hodos-loop --limits: no budget open (--start N)", 2));
  }

  @Test
  void whenOnMainsPowerThenTheBatteryReadingSaysSoAndExit0() {
    BudgetReading reading =
        new WeeklyBudget(new TestContextBuilder(repository).build(terminal)).battery();

    assertThat(reading).isEqualTo(new BudgetReading("battery above its floor or on AC", 0));
  }
}
