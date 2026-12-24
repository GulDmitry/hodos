package dev.hodos.cli;

import dev.hodos.adapter.json.AdviceJson;
import dev.hodos.adapter.json.FindingsJson;
import dev.hodos.adapter.json.GateResultsJson;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.cache.AskedTree;
import dev.hodos.core.cache.Sha256;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.Cache;
import dev.hodos.core.port.SpecTree;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

final class CachedGates {

  private static final String LEAKS = "leaks";

  private final Cache cache;
  private final String runKey;
  private boolean clean;

  CachedGates(Cache cache, String runKey) {
    this.cache = cache;
    this.runKey = runKey;
  }

  // `leaks` reads the git-ignored terms file, so it runs live and no entry is written while it
  // reports: an entry derived from a term would keep the term on disk.
  List<GateResult> run(List<Gate> gates, SpecTree tree, boolean whole) {
    Optional<GateResult> leaks =
        gates.stream()
            .filter(gate -> LEAKS.equals(gate.id()))
            .findFirst()
            .map(gate -> gate.run(tree));
    clean = leaks.filter(result -> result.findings().isEmpty()).isPresent();
    GateResultsJson json = new GateResultsJson();
    String entry = "run\t" + runKey;
    Map<String, GateResult> results =
        cache
            .read(entry)
            .flatMap(json::read)
            .filter(kept ->
                kept.asked().entrySet().stream()
                    .allMatch(asked -> tree.holds(asked.getKey()) == asked.getValue()))
            .map(GateResultsJson.Kept::results)
            .filter(kept ->
                gates.stream()
                    .allMatch(gate -> LEAKS.equals(gate.id()) || kept.containsKey(gate.id())))
            .orElseGet(() -> ran(gates, tree, whole ? Optional.of(entry) : Optional.empty()));
    return gates.stream()
        .map(gate ->
            LEAKS.equals(gate.id())
                ? leaks.orElseThrow()
                : Objects.requireNonNull(results.get(gate.id())))
        .toList();
  }

  private Map<String, GateResult> ran(List<Gate> gates, SpecTree tree, Optional<String> entry) {
    AskedTree asked = new AskedTree(tree);
    Map<String, GateResult> ran = new LinkedHashMap<>();
    gates.stream()
        .filter(gate -> !LEAKS.equals(gate.id()))
        .forEach(gate -> ran.put(gate.id(), gate.run(asked)));
    if (clean) {
      entry.ifPresent(key -> cache.write(key, new GateResultsJson().write(ran, asked.asked())));
    }
    return ran;
  }

  List<Recommendation> advice(List<Finding> kept, Supplier<List<Recommendation>> advised) {
    if (!clean) {
      return advised.get();
    }
    AdviceJson json = new AdviceJson();
    String entry = String.join("\t", "advice", runKey, Sha256.of(new FindingsJson().write(kept)));
    return cache
        .read(entry)
        .flatMap(json::read)
        .orElseGet(() -> {
          List<Recommendation> recommendations = advised.get();
          cache.write(entry, json.write(recommendations));
          return recommendations;
        });
  }
}
