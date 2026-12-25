package dev.hodos.harness.launch;

import dev.hodos.harness.port.Machine;
import dev.hodos.harness.seam.Room;
import dev.hodos.harness.verb.Context;
import java.util.Optional;

// Whether the machine has room for a coding launch: disk for its worktree, memory without swapping,
// and for a spawned agent a slot beside the running ones.
public final class LaunchRoom implements Room {

  private static final long GIB = 1L << 30;
  // ENOSPC killed six agents at once below this.
  private static final long MIN_FREE_GB = 10;
  private static final int MIN_FREE_PERCENT = 30;
  // macOS pages idle memory out while plenty is free, so only a jump this size means pressure.
  private static final double SWAP_GROWTH_MB = 1024;
  private static final String SWAP = "swap-used";

  private final Context context;

  public LaunchRoom(Context context) {
    this.context = context;
  }

  @Override
  public Optional<String> refusal(int running) {
    return machine("--spawn")
        .or(() -> {
          int slots = new MachineSlots(context).cap();
          return running < slots
              ? Optional.empty()
              : Optional.of(
                  "hodos-loop --spawn: refused, running=%d slots=%d: let a running agent finish."
                      .formatted(running, slots));
        });
  }

  // The verb is the one refused, as its line names it.
  Optional<String> machine(String verb) {
    Machine machine = context.ports().machine();
    long freeGb = machine.freeBytes(context.repository()) / GIB;
    if (freeGb < MIN_FREE_GB) {
      return Optional.of(
          ("hodos-loop %s: refused, free disk %d GB < %d GB;"
                  + " close finished tasks; their worktrees go with them.")
              .formatted(verb, freeGb, MIN_FREE_GB));
    }
    String memory = machine.memory();
    Optional<Integer> free = MemoryReading.freePercent(memory);
    if (free.isPresent() && free.get() < MIN_FREE_PERCENT) {
      return pressure(verb, "memory free %d%% < %d%%".formatted(free.get(), MIN_FREE_PERCENT));
    }
    Optional<String> used = MemoryReading.swapUsed(memory);
    if (used.isEmpty()) {
      return Optional.empty();
    }
    String last = context.state().read(SWAP).orElse(used.get());
    context.state().write(SWAP, used.get() + "\n");
    if (Double.parseDouble(used.get()) - Double.parseDouble(last) >= SWAP_GROWTH_MB) {
      return pressure(
          verb, "swap used grew %sM -> %sM since the last check".formatted(last, used.get()));
    }
    return Optional.empty();
  }

  private static Optional<String> pressure(String verb, String reason) {
    return Optional.of(
        "hodos-loop " + verb + ": refused, " + reason + "; let a running agent finish.");
  }
}
