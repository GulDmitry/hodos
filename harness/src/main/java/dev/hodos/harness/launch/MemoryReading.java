package dev.hodos.harness.launch;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// `memory_pressure` and `sysctl -n vm.swapusage`, as Machine.memory() returns them.
final class MemoryReading {

  private static final Pattern FREE = Pattern.compile("free percentage: *(\\d+)%");
  private static final Pattern SWAP_USED = Pattern.compile("used = *([0-9.]+)M");

  private MemoryReading() {}

  static Optional<Integer> freePercent(String text) {
    Matcher free = FREE.matcher(text);
    return free.find() ? Optional.of(Integer.parseInt(free.group(1))) : Optional.empty();
  }

  static Optional<String> swapUsed(String text) {
    Matcher swap = SWAP_USED.matcher(text);
    return swap.find() ? Optional.of(swap.group(1)) : Optional.empty();
  }
}
