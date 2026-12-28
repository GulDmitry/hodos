package dev.hodos.harness.launch;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FreeSlotsVerbTest {

  @TempDir private Path repository;

  @Test
  void whenNoLoopSessionRunsThenFreeSlotsPrints0() {
    TestLoopBuilder builder = new TestLoopBuilder(repository).agents("agent-1");

    int exit = new FreeSlotsVerb(builder.build()).call();

    assertThat(exit).isZero();
    assertThat(builder.terminal()).isEqualTo("0\n");
  }

  @Test
  void whenOneLoopSessionRunsThenFreeSlotsPrintsTheSlotsLeft() {
    TestLoopBuilder builder = new TestLoopBuilder(repository).agents("agent-1").load(0, 2);

    new FreeSlotsVerb(builder.build()).call();

    assertThat(builder.terminal()).isEqualTo("7\n");
  }
}
