package dev.hodos.loop.fake;

import dev.hodos.loop.agent.AgentRegistry;
import dev.hodos.loop.port.Ports;
import dev.hodos.loop.process.RunningBuilds;
import dev.hodos.loop.seam.Agents;
import dev.hodos.loop.seam.BudgetReading;
import dev.hodos.loop.seam.ContextLoad;
import dev.hodos.loop.seam.Room;
import dev.hodos.loop.seam.RunningWork;
import dev.hodos.loop.verb.Context;
import dev.hodos.loop.verb.Loop;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

// A Loop over a TestContextBuilder context, its terminal kept for reading. Its seams answer fixed
// values; realWork() puts in the real agents and running work over the context.
public final class TestLoopBuilder {

  private final TestContextBuilder context;
  private final StringWriter terminal = new StringWriter();
  private BudgetReading budget = new BudgetReading("budget 10/50 % weekly", 0);
  private List<String> running = List.of();
  private List<String> agents = List.of();
  private Room room = spawned -> Optional.empty();
  private boolean realWork;
  private Optional<ContextLoad> load = Optional.empty();

  public TestLoopBuilder(Path repository) {
    this.context = new TestContextBuilder(repository);
  }

  public TestLoopBuilder ports(Ports ports) {
    context.ports(ports);
    return this;
  }

  public TestLoopBuilder budget(String line, int exit) {
    budget = new BudgetReading(line, exit);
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
    room = given;
    return this;
  }

  public TestLoopBuilder load(long grown, int running) {
    load = Optional.of(new ContextLoad(grown, running));
    return this;
  }

  public TestLoopBuilder realWork() {
    realWork = true;
    return this;
  }

  public Loop build() {
    Context built = context.build(terminal);
    AgentRegistry registry = new AgentRegistry(built);
    Agents live = realWork ? registry : new FakeAgents(agents);
    RunningWork work = realWork ? new RunningBuilds(built, registry) : new FakeRunningWork(running);
    Optional<ContextLoad> session = load;
    return new Loop(
        built, new FakeBudget(budget, budget), work, live, () -> 0, room, () -> session);
  }

  public String terminal() {
    return terminal.toString();
  }
}
