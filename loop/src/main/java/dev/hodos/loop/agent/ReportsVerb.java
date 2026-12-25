package dev.hodos.loop.agent;

import dev.hodos.loop.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--reports", aliases = "-R")
public final class ReportsVerb implements Callable<Integer> {

  private final Loop loop;

  public ReportsVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.context().terminal().notBuilt("--reports");
  }
}
