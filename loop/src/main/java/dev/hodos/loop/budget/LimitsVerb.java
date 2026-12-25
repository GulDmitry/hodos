package dev.hodos.loop.budget;

import dev.hodos.loop.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--limits")
public final class LimitsVerb implements Callable<Integer> {

  private final Loop loop;

  public LimitsVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.context().terminal().notBuilt("--limits");
  }
}
