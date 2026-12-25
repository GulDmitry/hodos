package dev.hodos.loop.launch;

import dev.hodos.loop.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--pace", aliases = "-p")
public final class PaceVerb implements Callable<Integer> {

  private final Loop loop;

  public PaceVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.context().terminal().notBuilt("--pace");
  }
}
