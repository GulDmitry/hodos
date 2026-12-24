package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class SymbolsGate implements Gate {

  private static final String ID = "symbols";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    return new GateResult(
        tree.graph().edges().stream()
            .filter(edge -> !edge.resolved())
            .map(SymbolsGate::finding)
            .flatMap(Optional::stream)
            .distinct()
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList(),
        tree.kinds().contains(NodeKind.CODE_SYMBOL)
            ? List.of()
            : List.of("no configured source root exists, so no code symbol was checked"));
  }

  private static Optional<Finding> finding(Edge edge) {
    String local = edge.to().local().orElse("");
    if (edge.kind() == EdgeKind.MENTIONS && local.startsWith("code:")) {
      return Optional.of(
          finding(
              edge,
              "symbol `"
                  + edge.reference()
                  + "` of `"
                  + edge.from().value()
                  + "` is declared in no source root"));
    }
    if (edge.kind() == EdgeKind.GOVERNS && local.startsWith("glob:")) {
      String capability = edge.from().local().orElse("");
      return Optional.of(
          finding(
              edge,
              "glob `"
                  + edge.reference()
                  + "` of capability `"
                  + capability.substring(capability.indexOf(':') + 1)
                  + "` matches no file"));
    }
    return Optional.empty();
  }

  private static Finding finding(Edge edge, String message) {
    return new Finding(ID, edge.span().file(), edge.span().firstLine(), message);
  }
}
