package dev.hodos.harness.fake;

import dev.hodos.harness.port.Agent;
import dev.hodos.harness.port.Board;
import dev.hodos.harness.port.Machine;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Ports;
import dev.hodos.harness.port.ProcessRow;
import dev.hodos.harness.port.Programs;
import dev.hodos.harness.port.Repo;
import dev.hodos.harness.port.Usage;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Holds one Ports record and swaps a component per call: a field per fake would pass three
// collaborators.
public final class TestPortsBuilder {

  private Ports ports = defaults(new FakeClock(Instant.parse("2026-01-05T08:00:00Z")));

  public TestPortsBuilder programs(Programs programs) {
    ports =
        new Ports(
            programs,
            ports.agent(),
            ports.repo(),
            ports.board(),
            ports.usage(),
            ports.machine(),
            ports.pause(),
            ports.clock());
    return this;
  }

  public TestPortsBuilder agent(Agent agent) {
    ports =
        new Ports(
            ports.programs(),
            agent,
            ports.repo(),
            ports.board(),
            ports.usage(),
            ports.machine(),
            ports.pause(),
            ports.clock());
    return this;
  }

  public TestPortsBuilder repo(Repo repo) {
    ports =
        new Ports(
            ports.programs(),
            ports.agent(),
            repo,
            ports.board(),
            ports.usage(),
            ports.machine(),
            ports.pause(),
            ports.clock());
    return this;
  }

  public TestPortsBuilder board(Board board) {
    ports =
        new Ports(
            ports.programs(),
            ports.agent(),
            ports.repo(),
            board,
            ports.usage(),
            ports.machine(),
            ports.pause(),
            ports.clock());
    return this;
  }

  public TestPortsBuilder usage(Usage usage) {
    ports =
        new Ports(
            ports.programs(),
            ports.agent(),
            ports.repo(),
            ports.board(),
            usage,
            ports.machine(),
            ports.pause(),
            ports.clock());
    return this;
  }

  public TestPortsBuilder machine(Machine machine) {
    ports =
        new Ports(
            ports.programs(),
            ports.agent(),
            ports.repo(),
            ports.board(),
            ports.usage(),
            machine,
            ports.pause(),
            ports.clock());
    return this;
  }

  public TestPortsBuilder loopProcesses(ProcessRow... below) {
    List<ProcessRow> rows = new ArrayList<>(List.of(new ProcessRow(4242, 1, "bash", "", "")));
    rows.addAll(List.of(below));
    return machine(new FakeMachine(new FakeMachine.Readings("", "", 0, rows)));
  }

  public TestPortsBuilder clock(FakeClock clock) {
    ports =
        new Ports(
            ports.programs(),
            ports.agent(),
            ports.repo(),
            ports.board(),
            ports.usage(),
            ports.machine(),
            clock,
            clock);
    return this;
  }

  public Ports build() {
    return ports;
  }

  private static Ports defaults(FakeClock clock) {
    return new Ports(
        new FakePrograms(new Outcome(0, "", "", false)),
        new FakeAgent(Map.of()),
        new FakeRepo("0000000", "release"),
        new FakeBoard(Map.of()),
        new FakeUsage(Optional.empty()),
        new FakeMachine(new FakeMachine.Readings("", "", Long.MAX_VALUE, List.of())),
        clock,
        clock);
  }
}
