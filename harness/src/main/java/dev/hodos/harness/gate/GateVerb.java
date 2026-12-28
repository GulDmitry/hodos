package dev.hodos.harness.gate;

import dev.hodos.harness.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--gate", aliases = "-g")
public final class GateVerb implements Callable<Integer> {

  private final Loop loop;

  public GateVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.endGate().run();
  }
}
