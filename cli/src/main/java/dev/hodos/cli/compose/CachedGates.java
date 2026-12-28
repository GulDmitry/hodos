package dev.hodos.cli.compose;

import dev.hodos.adapter.json.AdviceJson;
import dev.hodos.adapter.json.FindingsJson;
import dev.hodos.adapter.json.GateResultsJson;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.cache.AskedTree;
import dev.hodos.core.digest.Sha256;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.port.Cache;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Supplier;
import java.util.stream.IntStream;

public final class CachedGates {

  private static final String LEAKS = "leaks";

  private final Set<String> uncached = Set.of(LEAKS, "hidden", "agents");
  private final Cache cache;
  private final String runKey;
  private boolean clean;

  public CachedGates(Cache cache, String runKey) {
    this.cache = cache;
    this.runKey = runKey;
  }

  // `leaks` reads the git-ignored terms file, so no entry is written while it reports: an entry
  // derived from a term would keep the term on disk. `hidden` and `agents` read files outside the
  // tree's sources, so each runs live.
  public List<GateResult> run(List<Gate> gates, SpecTree tree, boolean whole) {
    Map<String, GateResult> live = new LinkedHashMap<>();
    gates.stream()
        .filter(gate -> uncached.contains(gate.id()))
        .forEach(gate -> live.put(gate.id(), gate.run(tree)));
    clean =
        Optional.ofNullable(live.get(LEAKS))
            .filter(result -> result.findings().isEmpty())
            .isPresent();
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
                    .allMatch(gate -> uncached.contains(gate.id()) || kept.containsKey(gate.id())))
            .orElseGet(() -> ran(gates, tree, whole ? Optional.of(entry) : Optional.empty()));
    return gates.stream()
        .map(gate ->
            Objects.requireNonNull(
                uncached.contains(gate.id()) ? live.get(gate.id()) : results.get(gate.id())))
        .toList();
  }

  private Map<String, GateResult> ran(List<Gate> gates, SpecTree tree, Optional<String> entry) {
    AskedTree asked = new AskedTree(tree);
    List<Gate> cached = gates.stream().filter(gate -> !uncached.contains(gate.id())).toList();
    List<GateResult> results = together(cached, asked);
    Map<String, GateResult> ran = new LinkedHashMap<>();
    IntStream.range(0, cached.size()).forEach(at -> ran.put(cached.get(at).id(), results.get(at)));
    if (clean) {
      entry.ifPresent(key -> cache.write(key, new GateResultsJson().write(ran, asked.asked())));
    }
    return ran;
  }

  // Gates run at once on virtual threads: the executor is the one structured way to wait for all of
  // them; restoring the interrupt flag is the one way to honour a thread's interruption.
  @SuppressWarnings("PMD.DoNotUseThreads")
  private static List<GateResult> together(List<Gate> gates, SpecTree tree) {
    try (ExecutorService threads = Executors.newVirtualThreadPerTaskExecutor()) {
      List<Future<GateResult>> started =
          gates.stream().map(gate -> threads.submit(() -> gate.run(tree))).toList();
      List<GateResult> results = new ArrayList<>();
      for (Future<GateResult> future : started) {
        results.add(future.get());
      }
      return results;
    } catch (ExecutionException failed) {
      throw unwrapped(failed);
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException(
          "Interrupted while " + gates.size() + " gates ran", interrupted);
    }
  }

  private static RuntimeException unwrapped(ExecutionException failed) {
    Throwable cause = failed.getCause();
    if (cause instanceof Error error) {
      throw error;
    }
    return cause instanceof RuntimeException error
        ? error
        : new IllegalStateException("A gate failed with " + cause, cause);
  }

  public List<Recommendation> advice(List<Finding> kept, Supplier<List<Recommendation>> advised) {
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
