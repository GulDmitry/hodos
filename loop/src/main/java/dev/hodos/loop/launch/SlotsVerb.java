package dev.hodos.loop.launch;

import dev.hodos.loop.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--slots", aliases = "-s")
public final class SlotsVerb implements Callable<Integer> {

  private final Loop loop;

  public SlotsVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.context().terminal().notBuilt("--slots");
  }
}
