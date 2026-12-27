package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;

public final class AnchorsGate implements Gate {

  private static final String ID = "anchors";

  private final boolean declared;

  public AnchorsGate(boolean declared) {
    this.declared = declared;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (!declared) {
      return new GateResult(
          List.of(), List.of("the profile declares no code mention, so no id in code was read"));
    }
    return GateResult.of(
        tree.graph().edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.REALIZES && !edge.resolved())
            .filter(edge -> edge.from().local().orElse("").startsWith("code:"))
            .map(edge ->
                new Finding(
                    ID,
                    edge.span().file(),
                    edge.span().firstLine(),
                    "id `"
                        + edge.reference()
                        + "` named in code is declared by no node, or by more than one"))
            .distinct()
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }
}
