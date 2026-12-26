package dev.hodos.core.org.render;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Cuts the facts of one context into capabilities: one a aggregate, a capability past its page
 * budget split into several pages, a capability under the floor joined to its neighbour while the
 * joined page still fits.
 */
final class CapabilityPlan {

  static final String GENERAL = "general";
  static final String NAMED = "named-elsewhere";
  private static final int FLOOR_SHARE = 4;

  private final int pageLines;
  private final FactPage page;

  CapabilityPlan(Limits limits) {
    this.pageLines = limits.pageLines();
    this.page = new FactPage(limits.nodeChars());
  }

  List<Capability> plan(List<Fact> facts) {
    Map<String, List<Fact>> aggregates = new TreeMap<>();
    facts.forEach(fact ->
        aggregates.computeIfAbsent(Slug.of(fact.aggregate()), _ -> new ArrayList<>()).add(fact));
    List<Capability> parts = new ArrayList<>();
    aggregates.forEach((name, held) -> parts.addAll(chunks(name, held)));
    return joined(parts);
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

  private List<Capability> joined(List<Capability> parts) {
    List<Capability> joined = new ArrayList<>();
    for (Capability part : parts) {
      Capability last = joined.isEmpty() ? null : joined.getLast();
      if (last != null && (small(last) || small(part)) && fits(last, part)) {
        joined.set(joined.size() - 1, merge(last, part));
      } else {
        joined.add(part);
      }
    }
    return joined;
  }

  private boolean small(Capability capability) {
    return page.lines(capability) < pageLines / FLOOR_SHARE;
  }

  private boolean fits(Capability left, Capability right) {
    return page.lines(merge(left, right)) <= pageLines;
  }

  private static Capability merge(Capability left, Capability right) {
    return of(left.name(), Stream.concat(left.facts().stream(), right.facts().stream()).toList());
  }

  private static Capability of(String name, List<Fact> facts) {
    return new Capability(name, facts, List.of());
  }

  private static String chunkName(String name, int at) {
    return at == 0 ? name : name + "-" + (at + 1);
  }
}
