package dev.hodos.loop.agent;

import dev.hodos.loop.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--issues", aliases = "-I")
public final class IssuesVerb implements Callable<Integer> {

  private final Loop loop;

  public IssuesVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.context().terminal().notBuilt("--issues");
  }
}
