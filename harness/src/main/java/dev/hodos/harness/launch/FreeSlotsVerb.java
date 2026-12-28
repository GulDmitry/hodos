package dev.hodos.harness.launch;

import dev.hodos.harness.verb.Context;
import dev.hodos.harness.verb.Loop;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--free-slots", aliases = "-F")
public final class FreeSlotsVerb implements Callable<Integer> {

  private final Loop loop;

  public FreeSlotsVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    Context context = loop.context();
    int free =
        loop.sessionLoad()
            .load()
            .map(load ->
                new LaunchAllowance()
                    .free(load, loop.agents().live().size(), new MachineSlots(context).cap()))
            .orElse(0);
    context.terminal().out().println(free);
    context.terminal().out().flush();
    return 0;
  }
}
