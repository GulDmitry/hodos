package dev.hodos.loop.fake;

import dev.hodos.loop.port.Ports;
import dev.hodos.loop.seam.BudgetReading;
import dev.hodos.loop.verb.Loop;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.List;

// A Loop over a TestContextBuilder context, its seams answering fixed values, its terminal kept
// for reading.
public final class TestLoopBuilder {

  private final TestContextBuilder context;
  private final StringWriter terminal = new StringWriter();
  private BudgetReading budget = new BudgetReading("budget 10/50 % weekly", 0);
  private List<String> running = List.of();
  private List<String> agents = List.of();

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

  public Loop build() {
    List<String> work = running;
    List<String> live = agents;
    return new Loop(
        context.build(terminal), new FakeBudget(budget, budget), () -> work, () -> live, () -> 0);
  }

  public String terminal() {
    return terminal.toString();
  }
}
