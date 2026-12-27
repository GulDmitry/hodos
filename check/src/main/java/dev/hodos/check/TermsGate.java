package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.TermName;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedSet;
import java.util.stream.Stream;

public final class TermsGate implements TreeGate {

  private static final String ID = "terms";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "it compares every definition of a term with its uses across pages";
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
    Map<String, SortedSet<String>> defined = meanings.files();
    List<Diagnostic> ambiguous =
        tree.graph().diagnostics().stream()
            .filter(diagnostic -> "ambiguous-reference".equals(diagnostic.code()))
            .toList();
    Stream<Finding> unresolved =
        tree.graph().edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.MENTIONS && !edge.resolved())
            .filter(edge -> edge.to().local().orElse("").startsWith(TermName.NAMESPACE + ":"))
            .filter(edge -> ambiguous.stream().noneMatch(diagnostic -> sees(diagnostic, edge)))
            .map(edge ->
                unresolved(
                    edge, Optional.ofNullable(defined.get(TermName.folded(edge.reference())))));
    return GateResult.of(
        Stream.concat(unresolved, meanings.findings().stream())
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static boolean sees(Diagnostic diagnostic, Edge edge) {
    String subject = diagnostic.subject();
    return diagnostic.spans().getFirst().equals(edge.span())
        && (subject.equals(edge.reference()) || subject.endsWith(" " + edge.reference()));
  }

  private static Finding unresolved(Edge edge, Optional<SortedSet<String>> files) {
    String term = "term `" + edge.reference() + "` of `" + edge.from().value() + "` is defined ";
    return new Finding(
        ID,
        edge.span().file(),
        edge.span().firstLine(),
        files
            .map(each -> term + "outside its reach, in " + String.join(", ", each))
            .orElse(term + "by no term node"));
  }
}
