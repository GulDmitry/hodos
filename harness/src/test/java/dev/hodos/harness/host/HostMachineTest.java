package dev.hodos.harness.host;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakePrograms;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.ProcessRow;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HostMachineTest {

  @TempDir private Path folder;

  @Test
  void whenPowerIsReadThenItIsWhatPmsetPrints() {
    FakePrograms programs =
        new FakePrograms(new Outcome(0, "Now drawing from 'AC Power'", "", false));

    assertThat(new HostMachine(programs, folder).power()).isEqualTo("Now drawing from 'AC Power'");
    assertThat(programs.ran().getFirst().command()).isEqualTo(List.of("pmset", "-g", "batt"));
  }

  @Test
  void whenMemoryIsReadThenThePressureAndTheSwapAreJoined() {
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of(
                "memory_pressure", new Outcome(0, "pressure;", "", false),
                "sysctl -n vm.swapusage", new Outcome(0, "swap", "", false)),
            new FakeClock(Instant.parse("2026-01-05T08:00:00Z")),
            Duration.ZERO);

    assertThat(new HostMachine(programs, folder).memory()).isEqualTo("pressure;swap");
  }

  @Test
  void whenTheFreeSpaceOfOneFolderIsReadThenItIsPositive() {
    assertThat(
            new HostMachine(new FakePrograms(new Outcome(0, "", "", false)), folder)
                .freeBytes(folder))
        .isPositive();
  }

  @Test
  void whenTheFreeSpaceOfOneMissingPathIsReadThenTheFailureNamesIt() {
    Path missing = folder.resolve("missing");

    assertThatThrownBy(() ->
            new HostMachine(new FakePrograms(new Outcome(0, "", "", false)), folder)
                .freeBytes(missing))
        .isInstanceOf(UncheckedIOException.class)
        .hasMessageContaining(missing.toString());
  }

  @Test
  void whenProcessesAreListedThenEachRowHoldsItsParentCommandDirectoryAndEnvironment() {
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of(
                "ps -A -wwE -o pid=,command=",
                new Outcome(0, " 10 /bin/sh -c x HOME=/h\n 11 tool\n", "", false),
                "ps -A -ww -o pid=,ppid=,command=",
                new Outcome(
                    0, "PID PPID COMMAND\n 10 1 /bin/sh -c x\n 11 10 tool\n 12 10\n", "", false),
                "lsof -nP -d cwd -Fn",
                new Outcome(0, "p10\nfcwd\nn/work/dir\np11\nn/other\n", "", false)),
            new FakeClock(Instant.parse("2026-01-05T08:00:00Z")),
            Duration.ZERO);

    assertThat(new HostMachine(programs, folder).processes())
        .containsExactly(
            new ProcessRow(10, 1, "/bin/sh -c x", "/work/dir", "HOME=/h"),
            new ProcessRow(11, 10, "tool", "/other", ""),
            new ProcessRow(12, 10, "", "", ""));
  }

  @Test
  void whenOneProcessIsSignalledThenKillGetsTheSignalAndThePid() {
    FakePrograms programs = new FakePrograms(new Outcome(0, "", "", false));

    new HostMachine(programs, folder).signal(42, "TERM");

    assertThat(programs.ran().getFirst().command()).isEqualTo(List.of("kill", "-TERM", "42"));
  }

  @Test
  void whenTheMachineIsKeptAwakeThenCaffeinateWatchesThePidAndItsOwnPidIsReturned() {
    FakePrograms programs = new FakePrograms(new Outcome(0, "", "", false));

    long started = new HostMachine(programs, folder).keepAwake(42);

    assertThat(started).isEqualTo(1);
    assertThat(programs.ran().getFirst().command())
        .isEqualTo(List.of("caffeinate", "-i", "-w", "42"));
  }
}
