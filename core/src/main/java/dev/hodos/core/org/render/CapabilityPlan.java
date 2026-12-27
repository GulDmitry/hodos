package dev.hodos.core.org.render;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Cuts the facts of one context into capabilities: one a aggregate, a capability past its page
 * budget split into several pages, a capability under the floor joined to its neighbour while the
 * joined page still fits.
 */
final class CapabilityPlan {

  static final String GENERAL = "general";
  static final String NAMED = "named-elsewhere";

  private final int pageLines;
  private final FactPage page;
  private final CapabilityJoin join;

  CapabilityPlan(Limits limits) {
    pageLines = limits.pageLines();
    page = new FactPage(limits.nodeChars());
    join = new CapabilityJoin(page, pageLines);
  }

  List<Capability> plan(List<Fact> facts) {
    Map<String, List<Fact>> aggregates = new TreeMap<>();
    facts.forEach(fact ->
        aggregates.computeIfAbsent(Slug.of(fact.aggregate()), _ -> new ArrayList<>()).add(fact));
    List<Capability> parts = new ArrayList<>();
    aggregates.forEach((name, held) -> parts.addAll(chunks(name, held)));
    return join.joined(parts);
  }

  private List<Capability> chunks(String name, List<Fact> facts) {
    List<Fact> sorted = facts.stream().sorted(Comparator.comparing(Fact::id)).toList();
    List<Capability> chunks = new ArrayList<>();
    List<Fact> current = new ArrayList<>();
    for (Fact fact : sorted) {
      current.add(fact);
      if (current.size() > 1 && page.lines(of(name, current)) > pageLines) {
        current.removeLast();
        chunks.add(of(chunkName(name, chunks.size()), current));
        current = new ArrayList<>(List.of(fact));
      }
    }
    chunks.add(of(chunkName(name, chunks.size()), current));
    return chunks;
  }

  List<Capability> named(List<Capability.Link> links) {
    List<Capability.Link> sorted =
        links.stream()
            .sorted(
                Comparator.comparing(Capability.Link::store)
                    .thenComparing(Capability.Link::capability)
                    .thenComparing(Capability.Link::fact))
            .toList();
    List<Capability> pages = new ArrayList<>();
    List<Capability.Link> current = new ArrayList<>();
    for (Capability.Link link : sorted) {
      boolean newHome = !current.isEmpty() && !sameHome(current.getLast(), link);
      current.add(link);
      if (newHome && page.lines(linked(NAMED, current)) > pageLines) {
        current.removeLast();
        pages.add(linked(chunkName(NAMED, pages.size()), current));
        current = new ArrayList<>(List.of(link));
      }
    }
    pages.add(linked(chunkName(NAMED, pages.size()), current));
    return pages;
  }

  private static boolean sameHome(Capability.Link left, Capability.Link right) {
    return left.store().equals(right.store()) && left.capability().equals(right.capability());
  }

  private static Capability linked(String name, List<Capability.Link> links) {
    return new Capability(name, List.of(), links);
  }

  private static Capability of(String name, List<Fact> facts) {
    return new Capability(name, facts, List.of());
  }

  private static String chunkName(String name, int at) {
    return at == 0 ? name : name + "-" + (at + 1);
  }
}
