package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public final class TermsGate implements Gate {

  private static final String ID = "terms";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (!tree.kinds().contains(NodeKind.TERM)) {
      return new GateResult(
          List.of(), List.of("the profile gives no glossary, so no term was checked"));
    }
    List<Node> terms =
        tree.graph().nodes().stream().filter(node -> node.kind() == NodeKind.TERM).toList();
    TermMeanings meanings = new TermMeanings(terms, ID);
    Set<String> words = meanings.words();
    Stream<Finding> undefined =
        tree.graph().edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.MENTIONS && !edge.resolved())
            .filter(edge -> edge.to().local().orElse("").startsWith("term:"))
            .filter(edge -> !words.contains(edge.reference()))
            .map(edge ->
                new Finding(
                    ID,
                    edge.span().file(),
                    edge.span().firstLine(),
                    "term `"
                        + edge.reference()
                        + "` of `"
                        + edge.from().value()
                        + "` is defined by no term node"));
    return GateResult.of(
        Stream.concat(undefined, meanings.findings().stream())
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }
}
