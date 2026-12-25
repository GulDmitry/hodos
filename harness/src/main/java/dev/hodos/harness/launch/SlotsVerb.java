package dev.hodos.harness.launch;

import dev.hodos.harness.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--slots", aliases = "-s")
public final class SlotsVerb implements Callable<Integer> {

  private final Loop loop;

  public SlotsVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    loop.context().terminal().out().println(new MachineSlots(loop.context()).cap());
    loop.context().terminal().out().flush();
    return 0;
  }
}
