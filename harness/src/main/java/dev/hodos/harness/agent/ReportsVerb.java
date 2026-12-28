package dev.hodos.harness.agent;

import dev.hodos.harness.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--reports", aliases = "-R")
public final class ReportsVerb implements Callable<Integer> {

  private final Loop loop;

  public ReportsVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    AgentRegistry registry = new AgentRegistry(loop.context());
    SpawnReport report = new SpawnReport(loop.context(), registry.files());
    for (String task : registry.unread()) {
      report.write(task);
      loop.context().terminal().out().println(registry.line(task));
      registry.files().write(task, "reported", "yes");
    }
    loop.context().terminal().out().flush();
    return 0;
  }
}
