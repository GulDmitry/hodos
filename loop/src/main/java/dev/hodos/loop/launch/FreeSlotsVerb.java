package dev.hodos.loop.launch;

import dev.hodos.loop.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--free-slots", aliases = "-F")
public final class FreeSlotsVerb implements Callable<Integer> {

  private final Loop loop;

  public FreeSlotsVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.context().terminal().notBuilt("--free-slots");
  }
}
