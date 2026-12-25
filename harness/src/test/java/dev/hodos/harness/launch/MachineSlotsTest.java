package dev.hodos.harness.launch;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeMachine;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MachineSlotsTest {

  @TempDir private Path repository;
  private final StringWriter terminal = new StringWriter();

  @ParameterizedTest
  @CsvSource({
    "8,   free percentage: 60%, 8",
    "8,   free percentage: 25%, 4",
    "8,   free percentage: 1%,  1",
    "0,   '',                   10"
  })
  void whenFreeMemoryDropsUnderHalfThenTheConfiguredSlotsShrinkInProportionToOneFloorOfOne(
      String configured, String memory, int cap) {
    Context context =
        new TestContextBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .machine(
                        new FakeMachine(
                            new FakeMachine.Readings("", memory, Long.MAX_VALUE, List.of())))
                    .build())
            .build(terminal);
    context.state().write("slots", configured);

    assertThat(new MachineSlots(context).cap()).isEqualTo(cap);
  }
}
