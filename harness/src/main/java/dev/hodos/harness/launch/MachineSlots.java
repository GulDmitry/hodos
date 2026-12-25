package dev.hodos.harness.launch;

import dev.hodos.harness.verb.Context;
import java.util.regex.Pattern;

// How many agents the machine carries: local/loop/slots (10 when absent or not a count), scaled
// down
// in proportion once free memory drops under half, to a floor of one.
public final class MachineSlots {

  private static final int DEFAULT = 10;
  private static final int FULL_FREE_PERCENT = 50;
  private static final Pattern COUNT = Pattern.compile("\\d{1,4}");

  private final Context context;

  public MachineSlots(Context context) {
    this.context = context;
  }

  public int cap() {
    int free =
        Math.min(
            FULL_FREE_PERCENT,
            MemoryReading.freePercent(context.ports().machine().memory())
                .orElse(FULL_FREE_PERCENT));
    return Math.max(1, configured() * free / FULL_FREE_PERCENT);
  }

  private int configured() {
    return context
        .state()
        .read("slots")
        .filter(text -> COUNT.matcher(text).matches())
        .map(Integer::parseInt)
        .filter(count -> count > 0)
        .orElse(DEFAULT);
  }
}
