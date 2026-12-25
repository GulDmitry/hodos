package dev.hodos.harness.launch;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeMachine;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LaunchRoomTest {

  @TempDir private Path repository;
  private final StringWriter terminal = new StringWriter();

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "free percentage: 29% | 100.00 | memory free 29% < 30%",
        "free percentage: 60% used = 1124.00M | 100.00 | swap used grew 100.00M -> 1124.00M since"
            + " the last check"
      })
  void whenFreeMemoryIsLowOrSwapGrewSinceTheLastCheckThenTheLaunchIsRefusedWithTheReason(
      String memory, String lastSwap, String reason) {
    Context context =
        new TestContextBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .machine(
                        new FakeMachine(
                            new FakeMachine.Readings("", memory, Long.MAX_VALUE, List.of())))
                    .build())
            .build(terminal);
    context.state().write("swap-used", lastSwap);

    assertThat(new LaunchRoom(context).machine("--spawn"))
        .contains("hodos-loop --spawn: refused, " + reason + "; let a running agent finish.");
  }

  @Test
  void whenSwapGrewLessThanOneGigabyteThenTheLaunchFitsAndTheNewReadingIsKept() {
    Context context =
        new TestContextBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .machine(
                        new FakeMachine(
                            new FakeMachine.Readings(
                                "",
                                "free percentage: 60% used = 1123.00M",
                                Long.MAX_VALUE,
                                List.of())))
                    .build())
            .build(terminal);
    context.state().write("swap-used", "100.00");

    assertThat(new LaunchRoom(context).machine("--may-launch")).isEmpty();
    assertThat(context.state().read("swap-used")).contains("1123.00");
  }

  @Test
  void whenTheRepositorysVolumeHasUnder10GbFreeThenOneLaunchIsRefused() {
    Context context =
        new TestContextBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .machine(
                        new FakeMachine(
                            new FakeMachine.Readings("", "", (10L << 30) - 1, List.of())))
                    .build())
            .build(terminal);

    assertThat(new LaunchRoom(context).machine("--may-launch"))
        .contains(
            "hodos-loop --may-launch: refused, free disk 9 GB < 10 GB;"
                + " close finished tasks; their worktrees go with them.");
  }

  @Test
  void whenEverySlotRunsAnAgentThenOneSpawnIsRefused() {
    Context context = new TestContextBuilder(repository).build(terminal);
    context.state().write("slots", "2");

    assertThat(new LaunchRoom(context).refusal(2))
        .contains("hodos-loop --spawn: refused, running=2 slots=2: let a running agent finish.");
  }
}
