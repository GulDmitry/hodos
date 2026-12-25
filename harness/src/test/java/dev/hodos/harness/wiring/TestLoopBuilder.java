package dev.hodos.harness.wiring;

import dev.hodos.harness.fake.FakeAgents;
import dev.hodos.harness.fake.FakeBudget;
import dev.hodos.harness.fake.FakeRunningWork;
import dev.hodos.harness.port.Ports;
import dev.hodos.harness.seam.Agents;
import dev.hodos.harness.seam.Budget;
import dev.hodos.harness.seam.BudgetReading;
import dev.hodos.harness.seam.ContextLoad;
import dev.hodos.harness.seam.EndGate;
import dev.hodos.harness.seam.Room;
import dev.hodos.harness.seam.RunningWork;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.verb.Loop;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

// A Loop over a TestContextBuilder context, its terminal kept for reading. Its seams answer fixed
// values; realWork(..) puts in the agents and running work the test names, built over the context.
// A fluent builder has one method per thing a test can set.
@SuppressWarnings("PMD.TooManyMethods")
public final class TestLoopBuilder {

  private final TestContextBuilder context;
  private final StringWriter terminal = new StringWriter();
  private Seams seams =
      new Seams(
          new FakeBudget(
              new BudgetReading("budget 10/50 % weekly", 0),
              new BudgetReading("budget 10/50 % weekly", 0)),
          () -> 0,
          _ -> Optional.empty());
  private List<String> running = List.of();
  private List<String> agents = List.of();
  private Function<Context, Real> real =
      _ -> new Real(new FakeAgents(agents), new FakeRunningWork(running));
  private Optional<ContextLoad> load = Optional.empty();

  public TestLoopBuilder(Path repository) {
    context = new TestContextBuilder(repository);
  }

  public TestLoopBuilder ports(Ports ports) {
    context.ports(ports);
    return this;
  }

  public TestLoopBuilder state(String name, String text) throws IOException {
    context.state(name, text);
    return this;
  }

  public TestLoopBuilder budget(String line, int exit) {
    seams =
        new Seams(
            new FakeBudget(new BudgetReading(line, exit), new BudgetReading(line, exit)),
            seams.endGate(),
            seams.room());
    return this;
  }

  public TestLoopBuilder budget(Budget given) {
    seams = new Seams(given, seams.endGate(), seams.room());
    return this;
  }

  public TestLoopBuilder endGate(EndGate given) {
    seams = new Seams(seams.budget(), given, seams.room());
    return this;
  }

  public TestLoopBuilder running(String... work) {
    running = List.of(work);
    return this;
  }

  public TestLoopBuilder agents(String... live) {
    agents = List.of(live);
    return this;
  }

  public TestLoopBuilder room(Room given) {
    seams = new Seams(seams.budget(), seams.endGate(), given);
    return this;
  }

  public TestLoopBuilder load(long grown, int running) {
    load = Optional.of(new ContextLoad(grown, running));
    return this;
  }

  public TestLoopBuilder realAgents(Function<Context, Agents> agents) {
    real = built -> new Real(agents.apply(built), new FakeRunningWork(running));
    return this;
  }

  public <A extends Agents> TestLoopBuilder realWork(
      Function<Context, A> agents, BiFunction<Context, A, RunningWork> work) {
    real =
        built -> {
          A made = agents.apply(built);
          return new Real(made, work.apply(built, made));
        };
    return this;
  }

  public Loop build() {
    Context built = context.build(terminal);
    Real work = real.apply(built);
    Optional<ContextLoad> session = load;
    return new Loop(
        built,
        seams.budget(),
        work.running(),
        work.agents(),
        seams.endGate(),
        seams.room(),
        () -> session);
  }

  public String terminal() {
    return terminal.toString();
  }

  private record Real(Agents agents, RunningWork running) {}

  // The fixed seams in one value, so the builder holds few collaborators.
  private record Seams(Budget budget, EndGate endGate, Room room) {}
}
