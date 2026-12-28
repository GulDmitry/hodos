package dev.hodos.harness.gate;

import dev.hodos.harness.verb.Loop;
import java.util.Optional;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

@Command(name = "--squash")
public final class SquashVerb implements Callable<Integer> {

  private final Loop loop;

  @Parameters(arity = "0..1", paramLabel = "<base>")
  private @Nullable String base;

  public SquashVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return new Squash(loop.context()).run(Optional.ofNullable(base));
  }
}
