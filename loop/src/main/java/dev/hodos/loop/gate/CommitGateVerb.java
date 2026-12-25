package dev.hodos.loop.gate;

import dev.hodos.loop.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--commit-gate", aliases = "-G")
public final class CommitGateVerb implements Callable<Integer> {

  private final Loop loop;

  public CommitGateVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.context().terminal().notBuilt("--commit-gate");
  }
}
