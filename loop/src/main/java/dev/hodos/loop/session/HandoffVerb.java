package dev.hodos.loop.session;

import dev.hodos.loop.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--handoff", aliases = "-H")
public final class HandoffVerb implements Callable<Integer> {

  private final Loop loop;

  public HandoffVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.context().terminal().notBuilt("--handoff");
  }
}
