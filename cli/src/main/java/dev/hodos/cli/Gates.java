package dev.hodos.cli;

import dev.hodos.adapter.filesystem.LeakTerms;
import dev.hodos.check.CitedLinesGate;
import dev.hodos.check.DuplicatesGate;
import dev.hodos.check.IndexGate;
import dev.hodos.check.LeakGate;
import dev.hodos.check.LinksGate;
import dev.hodos.check.ReachableGate;
import dev.hodos.check.ReferencesGate;
import dev.hodos.check.ShapeGate;
import dev.hodos.check.SizeGate;
import dev.hodos.check.StructureGate;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.gate.Gate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;
import java.util.Set;
import java.util.function.Supplier;

final class Gates {

  private final Configuration configuration;
  private final LeakTerms leakTerms;
  private final Set<String> allowed;

  Gates(Configuration configuration, LeakTerms leakTerms, Set<String> allowed) {
    this.configuration = configuration;
    this.leakTerms = leakTerms;
    this.allowed = Set.copyOf(allowed);
  }

  static SequencedMap<String, String> descriptions() {
    SequencedMap<String, String> gates = new LinkedHashMap<>();
    gates.put("links", "Every relative link and anchor resolves.");
    gates.put("structure", "No id is declared twice and the profile claims every structure.");
    gates.put("reachable", "Every document is reached by links from a root.");
    gates.put("size", "Pages, nodes and sentences stay within their budgets.");
    gates.put("lines", "No prose cites a line number.");
    gates.put("leaks", "No page names a term of the git-ignored leak terms file.");
    gates.put("references", "Every reference resolves to exactly one node.");
    gates.put("shape", "Requirements have scenarios, scenarios WHEN and THEN, specs a Purpose.");
    gates.put("duplicates", "No requirement is stated twice.");
    gates.put("index", "The index lists every capability once, with its spec's Purpose.");
    return gates;
  }

  List<Gate> select(Set<String> ids) {
    Map<String, Supplier<Gate>> all = new LinkedHashMap<>();
    all.put("links", LinksGate::new);
    all.put("structure", StructureGate::new);
    all.put("reachable", () -> new ReachableGate(configuration.roots()));
    all.put("size", () -> new SizeGate(configuration.budgets()));
    all.put("lines", CitedLinesGate::new);
    all.put(
        "leaks",
        () -> new LeakGate(configuration.leakTerms(), leakTerms.read(configuration.leakTerms())));
    all.put("references", () -> new ReferencesGate(allowed));
    all.put("shape", ShapeGate::new);
    all.put("duplicates", DuplicatesGate::new);
    all.put("index", () -> new IndexGate(configuration.index()));
    return all.entrySet().stream()
        .filter(entry -> ids.isEmpty() || ids.contains(entry.getKey()))
        .map(entry -> entry.getValue().get())
        .toList();
  }
}
