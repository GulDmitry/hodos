package dev.hodos.harness.budget;

import dev.hodos.harness.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--refused")
public final class RefusedVerb implements Callable<Integer> {

  private final Loop loop;

  public RefusedVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return new Limits(loop.context())
        .run(LimitsMode.UNTIL_REFUSED, "")
        .printTo(loop.context().terminal().out());
  }
}
