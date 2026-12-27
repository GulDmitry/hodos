package dev.hodos.harness.board;

import dev.hodos.harness.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

@Command(name = "--measure")
public final class MeasureVerb implements Callable<Integer> {

  private final Loop loop;

  // Read when the verb is built; picocli needs it declared now.
  @Parameters(arity = "1", paramLabel = "<task>")
  void task(String value) {}

  public MeasureVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.context().terminal().notBuilt("--measure");
  }
}
