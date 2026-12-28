package dev.hodos.core.org.render;

import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** One line a capability: the index a store answers its first question with. */
final class StoreIndex {

  private StoreIndex() {}

  static String render(StorePlan store) {
    int facts = store.capabilities().stream().mapToInt(each -> each.facts().size()).sum();
    return "# "
        + store.name()
        + " store\n\n"
        + store.capabilities().size()
        + " capabilities and "
        + facts
        + " facts, read from code and contracts.\n\n"
        + store.capabilities().stream()
            .sorted(Comparator.comparing(Capability::name))
            .map(StoreIndex::line)
            .collect(Collectors.joining());
  }

  private static String line(Capability capability) {
    Map<String, Integer> kinds = new TreeMap<>();
    capability.facts().forEach(fact -> kinds.merge(fact.kind().label(), 1, Integer::sum));
    return "- ["
        + capability.name()
        + "]("
        + capability.name()
        + "/spec.md): "
        + capability.facts().size()
        + " facts: "
        + kinds.entrySet().stream()
            .map(entry -> entry.getValue() + " " + entry.getKey())
            .collect(Collectors.joining(", "))
        + "\n";
  }
}
