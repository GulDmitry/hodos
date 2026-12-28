package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.PageGate;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecPage;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

public final class SymbolsGate implements PageGate {

  private static final String ID = "symbols";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree, String path) {
    SpecPage page = tree.page(path);
    return new GateResult(
        page.edges().stream()
            .filter(edge -> !edge.resolved())
            .map(SymbolsGate::finding)
            .flatMap(Optional::stream)
            .distinct()
            .sorted(Comparator.comparingInt(Finding::line))
            .toList(),
        Stream.concat(
                tree.kinds().contains(NodeKind.CODE_SYMBOL)
                    ? Stream.<String>empty()
                    : Stream.of("no configured source root exists, so no code symbol was checked"),
                page.diagnostics().stream()
                    .filter(each -> Diagnostic.UNPARSED_SOURCE.equals(each.code()))
                    .map(each ->
                        each.code()
                            + ": "
                            + each.subject()
                            + ":"
                            + each.spans().getFirst().firstLine()
                            + " does not parse")
                    .distinct()
                    .sorted())
            .toList());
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
