package dev.hodos.harness.run;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeBudget;
import dev.hodos.harness.fake.FakeMachine;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.seam.BudgetReading;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CompanionsTest {

  @TempDir private Path repository;

  @Test
  void whenOneLoopStartsThenCaffeinateFollowsTheLoopsPidBesideTwoWatches() throws Exception {
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/pid"), "50\n");
    FakeMachine machine = new FakeMachine(new FakeMachine.Readings("", "", 0, List.of()));
    List<Runnable> watches = new ArrayList<>();
    Companions companions =
        new Companions(
            new TestLoopBuilder(repository)
                .ports(new TestPortsBuilder().machine(machine).build())
                .build(),
            watches::add);

    companions.start();

    assertThat(machine.signals()).containsExactly("awake 50");
    assertThat(watches).hasSize(2);
  }

  @Test
  void whenOnBatteryAtItsFloorThenCaffeinateIsReleased() throws Exception {
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/pid"), "50\n");
    FakeMachine machine = new FakeMachine(new FakeMachine.Readings("", "", 0, List.of()));
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .budget(
                new FakeBudget(
                    new BudgetReading("budget", 0), new BudgetReading("STOP-BATTERY", 4)))
            .ports(new TestPortsBuilder().machine(machine).build());
    Companions companions = new Companions(loop.build(), _ -> {});
    companions.start();

    boolean released = companions.released();

    assertThat(released).isTrue();
    assertThat(machine.signals()).containsExactly("awake 50", "TERM 51");
    assertThat(loop.terminal()).contains("on battery at its floor; caffeinate released");
  }
}
