package dev.hodos.cli;

import dev.hodos.adapter.filesystem.LeakTerms;
import dev.hodos.check.CitedLinesGate;
import dev.hodos.check.LeakGate;
import dev.hodos.check.LinksGate;
import dev.hodos.check.ReachableGate;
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

  Gates(Configuration configuration, LeakTerms leakTerms) {
    this.configuration = configuration;
    this.leakTerms = leakTerms;
  }

  static SequencedMap<String, String> descriptions() {
    SequencedMap<String, String> gates = new LinkedHashMap<>();
    gates.put("links", "Every relative link and anchor resolves.");
    gates.put("structure", "No id is declared twice and the profile claims every structure.");
    gates.put("reachable", "Every document is reached by links from a root.");
    gates.put("size", "Pages, nodes and sentences stay within their budgets.");
    gates.put("lines", "No prose cites a line number.");
    gates.put("leaks", "No page names a term of the git-ignored leak terms file.");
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
    return all.entrySet().stream()
        .filter(entry -> ids.isEmpty() || ids.contains(entry.getKey()))
        .map(entry -> entry.getValue().get())
        .toList();
  }
}
