package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class OutcomesGate implements TreeGate {

  private static final String ID = "outcomes";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "it compares the outcomes that scenarios of different requirements give one situation";
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (!tree.kinds().contains(NodeKind.STATE)) {
      return new GateResult(
          List.of(), List.of("the profile gives no states, so no outcome was checked"));
    }
    StateNames names = new StateNames(tree.graph().nodes());
    Situations situations = new Situations(tree.graph());
    List<Situated> scenarios =
        Machines.ofKind(tree.graph().nodes(), NodeKind.SCENARIO).stream()
            .sorted(Comparator.comparing(Node::span))
            .map(scenario ->
                new Situated(scenario, situations.of(scenario), outcomes(names, scenario)))
            .toList();
    return GateResult.of(
        IntStream.range(0, scenarios.size())
            .boxed()
            .flatMap(later -> conflicts(scenarios.subList(0, later), scenarios.get(later)))
            .toList());
  }

  private static Map<String, String> outcomes(StateNames names, Node scenario) {
    return names.set(Machines.field(scenario, "then")).stream()
        .collect(
            Collectors.toMap(
                Machines.Named::entity, Machines.Named::state, (one, _) -> one, TreeMap::new));
  }

  private static Stream<Finding> conflicts(List<Situated> earlier, Situated later) {
    return earlier.stream()
        .filter(
            before -> later.situation().isPresent() && later.situation().equals(before.situation()))
        .flatMap(before -> conflicts(before, later));
  }

  private static Stream<Finding> conflicts(Situated before, Situated after) {
    return after.outcomes().entrySet().stream()
        .filter(set ->
            before.outcomes().containsKey(set.getKey())
                && !set.getValue().equals(before.outcomes().get(set.getKey())))
        .map(set -> finding(before, after, set.getKey()));
  }

  private static Finding finding(Situated before, Situated after, String entity) {
    return new Finding(
        ID,
        after.scenario().span().file(),
        after.scenario().span().firstLine(),
        "scenario `%s` sets `%s` to `%s`, `%s` in the same situation to `%s`"
            .formatted(
                after.scenario().id().value(),
                entity,
                after.outcomes().get(entity),
                before.scenario().id().value(),
                before.outcomes().get(entity)));
  }

  private record Situated(
      Node scenario, Optional<String> situation, Map<String, String> outcomes) {}
}
