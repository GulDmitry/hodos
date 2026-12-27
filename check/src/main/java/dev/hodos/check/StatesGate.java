package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public final class StatesGate implements TreeGate {

  private static final String ID = "states";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "it compares every state a scenario names with the states declared across pages";
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (!tree.kinds().contains(NodeKind.STATE)) {
      return new GateResult(
          List.of(), List.of("the profile gives no states, so no state was checked"));
    }
    List<Node> nodes = tree.graph().nodes();
    Machines machines = new Machines(nodes);
    StateNames names = new StateNames(nodes);
    Stream<Finding> undeclared =
        Machines.ofKind(nodes, NodeKind.SCENARIO).stream()
            .flatMap(scenario ->
                Machines.clauses(scenario)
                    .flatMap(clause -> names.named(clause).stream())
                    .filter(named -> !machines.declares(named))
                    .distinct()
                    .map(named ->
                        finding(
                            scenario,
                            named,
                            "named by `" + scenario.id().value() + "` is not declared")));
    Set<String> valueSets = machines.withoutTransitions();
    Stream<Finding> deadEnds =
        machines
            .deadEnds()
            .filter(state -> !valueSets.contains(Machines.of(state).entity()))
            .map(state -> finding(state, "is not terminal and has no transition out"));
    Stream<Finding> unreachable =
        machines
            .unreachable()
            .filter(state -> !valueSets.contains(Machines.of(state).entity()))
            .map(state ->
                finding(state, "is reached by no chain of transitions from an initial state"));
    return new GateResult(
        Stream.of(undeclared, deadEnds, unreachable)
            .flatMap(each -> each)
            .sorted(
                Comparator.comparing(Finding::path)
                    .thenComparingInt(Finding::line)
                    .thenComparing(Finding::message))
            .toList(),
        valueSets.stream()
            .sorted()
            .map(entity ->
                "entity `"
                    + entity
                    + "` has states and no transition, so its states read as a value set and no"
                    + " chain was checked")
            .toList());
  }

  private static Finding finding(Node state, String what) {
    return finding(state, Machines.of(state), what);
  }

  private static Finding finding(Node at, Machines.Named named, String what) {
    return new Finding(
        ID,
        at.span().file(),
        at.span().firstLine(),
        "state `" + named.state() + "` of `" + named.entity() + "` " + what);
  }
}
