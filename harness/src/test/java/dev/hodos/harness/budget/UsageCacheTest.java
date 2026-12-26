package dev.hodos.harness.budget;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.TestCodexbarBuilder;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.StringWriter;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class UsageCacheTest {

  @TempDir private Path repository;
  private final FakeClock clock = new FakeClock(Instant.parse("2026-01-05T08:00:00Z"));
  private final AtomicInteger reads = new AtomicInteger();

  private Context context() {
    return new TestContextBuilder(repository)
        .ports(
            new TestPortsBuilder()
                .clock(clock)
                .usage(() -> {
                  reads.incrementAndGet();
                  return Optional.of(new TestCodexbarBuilder().build());
                })
                .build())
        .build(new StringWriter());
  }

  @Test
  void whenTwoBudgetChecksRunWithin90SecondsThenCodexbarIsReadOnce() {
    Context context = context();
    context.state().write("budget.json", "{\"baseline\": 30, \"budget\": 5, \"since\": \"s\"}");

    new Limits(context).run(LimitsMode.BUDGET, "");
    clock.pause(Duration.ofSeconds(90));
    Verdict second = new Limits(context).run(LimitsMode.BUDGET, "");

    assertThat(reads).hasValue(1);
    assertThat(second.lines()).isNotEmpty();
  }

  @Test
  void whenTheReadingIsOlderThan90SecondsThenCodexbarIsReadAgain() {
    Context context = context();
    context.state().write("budget.json", "{\"baseline\": 30, \"budget\": 5, \"since\": \"s\"}");

    new Limits(context).run(LimitsMode.BUDGET, "");
    clock.pause(Duration.ofSeconds(91));
    new Limits(context).run(LimitsMode.BUDGET, "");

    assertThat(reads).hasValue(2);
  }

  @Test
  void whenABudgetIsOpenedThenCodexbarIsReadAnewWhateverTheAgeOfTheReading() {
    Context context = context();

    new Limits(context).run(LimitsMode.REPORT, "");
    new Limits(context).run(LimitsMode.START, "5");

    assertThat(reads).hasValue(2);
  }
}
