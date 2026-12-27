package dev.hodos.harness.gate;

import dev.hodos.harness.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

@Command(name = "--squash")
public final class SquashVerb implements Callable<Integer> {

  private final Loop loop;

  // Read when the verb is built; picocli needs it declared now.
  @Parameters(arity = "0..1", paramLabel = "<base>")
  void base(String value) {}

  public SquashVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.context().terminal().notBuilt("--squash");
  }
}
