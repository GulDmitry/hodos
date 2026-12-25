package dev.hodos.loop.session;

import dev.hodos.loop.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--tick", aliases = "-t")
public final class TickVerb implements Callable<Integer> {

  private final Loop loop;

  public TickVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.context().terminal().notBuilt("--tick");
  }
}
