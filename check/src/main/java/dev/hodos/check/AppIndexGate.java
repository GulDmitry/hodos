package dev.hodos.check;

import dev.hodos.core.appindex.AppIndex;
import dev.hodos.core.appindex.AppIndexCompiler;
import dev.hodos.core.appindex.Card;
import dev.hodos.core.appindex.Step;
import dev.hodos.core.appindex.UnreadableAppIndex;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
import dev.hodos.core.port.AppIndexStore;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class AppIndexGate implements TreeGate {

  private static final String ID = "app-index";

  private final AppIndexStore store;
  private final AppIndexCompiler compiler;
  private final String file;

  public AppIndexGate(AppIndexStore store, AppIndexCompiler compiler, String file) {
    this.store = store;
    this.compiler = compiler;
    this.file = file;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "it compares the stored app index with the steps and states of every requirement";
  }

  @Override
  public GateResult run(SpecTree tree) {
    Optional<AppIndex> stored;
    try {
      stored = store.read();
    } catch (UnreadableAppIndex _) {
      return GateResult.of(
          List.of(
              finding("the stored file is no app index; run hodos app-index to write it again")));
    }
    if (stored.isEmpty()) {
      return new GateResult(
          List.of(), List.of("no app index is stored at `" + file + "`, so none was checked"));
    }
    Set<String> held =
        tree.graph().nodes().stream().map(node -> node.id().value()).collect(Collectors.toSet());
    AppIndex now = compiler.compile(tree.graph());
    Stream<Finding> dangling = stored.get().cards().stream().flatMap(card -> dangling(card, held));
    Stream<Finding> stale =
        stored.get().cards().stream()
            .flatMap(card ->
                now.card(card.id())
                    .map(compiled -> changed(card, compiled))
                    .orElseGet(() ->
                        Stream.of(finding("card `" + card.id() + "` is gone from the tree"))));
    Stream<Finding> added =
        now.cards().stream()
            .filter(card -> stored.get().card(card.id()).isEmpty())
            .map(card -> finding("card `" + card.id() + "` is missing from the stored app index"));
    return GateResult.of(Stream.of(dangling, stale, added).flatMap(each -> each).toList());
  }

  private Stream<Finding> dangling(Card card, Set<String> held) {
    return Stream.of(
            card.steps().stream().map(Step::node),
            card.steps().stream().flatMap(step -> step.screen().stream()),
            card.states().stream())
        .flatMap(each -> each)
        .filter(node -> !held.contains(node))
        .distinct()
        .map(node ->
            finding(
                "card `" + card.id() + "` names `" + node + "`, which the tree no longer holds"));
  }

  private Stream<Finding> changed(Card stored, Card compiled) {
    return stored.fingerprint().equals(compiled.fingerprint())
        ? Stream.empty()
        : Stream.of(
            finding(
                "card `"
                    + stored.id()
                    + "` is stale: its requirement changed; run hodos app-index"));
  }

  private Finding finding(String message) {
    return new Finding(ID, file, 1, message);
  }
}
