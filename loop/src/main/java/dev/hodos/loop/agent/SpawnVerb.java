package dev.hodos.loop.agent;

import dev.hodos.loop.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--spawn", aliases = "-S")
public final class SpawnVerb implements Callable<Integer> {

  private final Loop loop;

  public SpawnVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.context().terminal().notBuilt("--spawn");
  }
}
