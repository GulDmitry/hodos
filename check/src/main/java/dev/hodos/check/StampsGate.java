package dev.hodos.check;

import dev.hodos.core.change.Stamps;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.finding.Stamp;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.port.StampStore;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;

public final class StampsGate implements Gate {

  private static final String ID = "stamps";
  private static final String FILE = "hodos-stamps.json";

  private final StampStore store;
  private final Exemptions exemptions;

  public StampsGate(StampStore store, Exemptions exemptions) {
    this.store = store;
    this.exemptions = exemptions;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    Optional<List<Stamp>> stored = store.read();
    if (stored.isEmpty()) {
      return new GateResult(
          List.of(), List.of("no " + FILE + ", so no reviewed link was judged suspect"));
    }
    SortedMap<Stamp, Span> now = new Stamps(path -> exemptions.exempt(ID, path)).of(tree);
    return GateResult.of(
        stored.get().stream()
            .flatMap(stamp -> judged(stamp, now).stream())
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static Optional<Finding> judged(Stamp stamp, SortedMap<Stamp, Span> now) {
    Optional<Map.Entry<Stamp, Span>> link =
        now.entrySet().stream().filter(each -> each.getKey().sameLink(stamp)).findFirst();
    if (link.isEmpty()) {
      return Optional.of(
          new Finding(
              ID,
              FILE,
              1,
              "the stamp of link "
                  + stamp.link()
                  + " is stale: the link is gone; run"
                  + " `hodos check --stamp`"));
    }
    return link.filter(each -> !each.getKey().fingerprint().equals(stamp.fingerprint()))
        .map(each ->
            new Finding(
                ID,
                each.getValue().file(),
                each.getValue().firstLine(),
                "link "
                    + stamp.link()
                    + " is suspect: its specification end changed since it was stamped; review"
                    + " it and run `hodos check --stamp`"));
  }
}
