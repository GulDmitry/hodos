package dev.hodos.loop.run;

import dev.hodos.loop.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

// The launcher's own call once its restarts are spent: the JVM that would stop everything is gone.
@Command(name = "--stop-all", hidden = true)
public final class StopAllVerb implements Callable<Integer> {

  private final Loop loop;

  public StopAllVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    new StopAll(loop).stop();
    return 0;
  }
}
