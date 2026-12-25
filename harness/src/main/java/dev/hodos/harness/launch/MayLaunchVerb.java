package dev.hodos.harness.launch;

import dev.hodos.harness.seam.ContextLoad;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.verb.Loop;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "--may-launch", aliases = "-m")
public final class MayLaunchVerb implements Callable<Integer> {

  private final Loop loop;

  public MayLaunchVerb(Loop loop) {
    this.loop = loop;
  }

  // Outside a loop session there is no context to fill, so only the machine can refuse.
  @Override
  public Integer call() {
    Context context = loop.context();
    Optional<String> refusal = new LaunchRoom(context).machine("--may-launch");
    if (refusal.isEmpty()) {
      Optional<ContextLoad> load = loop.sessionLoad().load();
      if (load.isPresent()) {
        refusal =
            new LaunchAllowance()
                .refusal(
                    load.get(),
                    loop.agents().live().size(),
                    new MachineSlots(context).cap(),
                    new PaceFile(context.state()).read());
      }
    }
    refusal.ifPresent(context.terminal().err()::println);
    context.terminal().err().flush();
    return refusal.isPresent() ? 2 : 0;
  }
}
