package dev.hodos.core.org.render;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Joins a capability under the floor to its neighbour while the joined page still fits. */
final class CapabilityJoin {

  private static final int FLOOR_SHARE = 4;

  private final FactPage page;
  private final int pageLines;

  CapabilityJoin(FactPage page, int pageLines) {
    this.page = page;
    this.pageLines = pageLines;
  }

  List<Capability> joined(List<Capability> parts) {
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
    return new Capability(
        left.name(),
        Stream.concat(left.facts().stream(), right.facts().stream()).toList(),
        List.of());
  }
}
