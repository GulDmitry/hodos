package dev.hodos.loop.launch;

import dev.hodos.loop.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--may-launch", aliases = "-m")
public final class MayLaunchVerb implements Callable<Integer> {

  private final Loop loop;

  public MayLaunchVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    return loop.context().terminal().notBuilt("--may-launch");
  }
}
