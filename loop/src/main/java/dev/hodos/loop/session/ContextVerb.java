package dev.hodos.loop.session;

import dev.hodos.loop.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--context", aliases = "-c")
public final class ContextVerb implements Callable<Integer> {

  private final Loop loop;

  public ContextVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.context().terminal().notBuilt("--context");
  }
}
