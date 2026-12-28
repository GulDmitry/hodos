package dev.hodos.core.org.render;

import dev.hodos.core.org.Store;
import dev.hodos.core.page.Tokens;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Splits a store past the flat index cap or the fan-out budget into numbered stores. */
final class StoreFit {

  private final Limits limits;

  StoreFit(Limits limits) {
    this.limits = limits;
  }

  List<StorePlan> fitted(String name, Store kind, List<Capability> caps) {
    List<Capability> sorted = caps.stream().sorted(Comparator.comparing(Capability::name)).toList();
    for (int parts = 1; ; parts++) {
      List<StorePlan> chunks = chunk(name, kind, sorted, parts);
      if (parts >= sorted.size() || chunks.stream().allMatch(this::fits)) {
        return chunks;
      }
    }
  }

  private static List<StorePlan> chunk(
      String name, Store kind, List<Capability> sorted, int parts) {
    int size = Math.ceilDiv(sorted.size(), parts);
    List<StorePlan> chunks = new ArrayList<>();
    for (int from = 0; from < sorted.size(); from += size) {
      List<Capability> held = sorted.subList(from, Math.min(from + size, sorted.size()));
      chunks.add(
          new StorePlan(chunks.isEmpty() ? name : name + "-" + (chunks.size() + 1), kind, held));
    }
    return chunks;
  }

  private boolean fits(StorePlan store) {
    return store.capabilities().size() <= limits.fanOut()
        && Tokens.of(StoreIndex.render(store)) <= limits.flatIndexTokens();
  }
}
