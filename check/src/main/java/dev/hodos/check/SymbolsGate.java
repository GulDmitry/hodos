package dev.hodos.check;

import dev.hodos.core.config.SourceCode;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.port.Symbols;
import dev.hodos.core.tree.Code;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class SymbolsGate implements Gate {

  private static final String ID = "symbols";

  private final SourceCode code;
  private final Symbols symbols;

  public SymbolsGate(SourceCode code, Symbols symbols) {
    this.code = code;
    this.symbols = symbols;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    List<Node> nodes = tree.graph().nodes();
    Stream<Finding> named =
        nodes.stream()
            .filter(node -> node.kind() == NodeKind.REQUIREMENT)
            .flatMap(requirement -> missing(tree, requirement, nested(nodes, requirement)));
    Map<String, Span> capabilities =
        nodes.stream()
            .filter(node -> node.kind() == NodeKind.CAPABILITY)
            .collect(Collectors.toMap(SymbolsGate::name, Node::span, (one, _) -> one));
    Stream<Finding> globs =
        code.governs().entrySet().stream()
            .flatMap(entry ->
                entry.getValue().stream()
                    .filter(glob -> !symbols.matches(glob))
                    .map(glob ->
                        unmatched(
                            entry.getKey(),
                            glob,
                            capabilities.getOrDefault(
                                entry.getKey(), new Span("hodos.yml", 1, 1)))));
    return GateResult.of(
        Stream.concat(named, globs)
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static Finding unmatched(String capability, String glob, Span span) {
    return new Finding(
        ID,
        span.file(),
        span.firstLine(),
        "glob `" + glob + "` of capability `" + capability + "` matches no file");
  }

  private static List<Span> nested(List<Node> nodes, Node requirement) {
    Span outer = requirement.span();
    return nodes.stream()
        .filter(node -> !node.equals(requirement))
        .map(Node::span)
        .filter(span -> span.file().equals(outer.file()) && contains(outer, span))
        .toList();
  }

  private static boolean contains(Span outer, Span inner) {
    return outer.firstLine() <= inner.firstLine() && inner.lastLine() <= outer.lastLine();
  }

  private Stream<Finding> missing(SpecTree tree, Node requirement, List<Span> nested) {
    Span span = requirement.span();
    return tree.document(span.file()).stream()
        .flatMap(Prose::of)
        .flatMap(List::stream)
        .flatMap(inline -> inline instanceof Code each ? Stream.of(each) : Stream.empty())
        .filter(each -> contains(span, each.span()))
        .filter(each -> nested.stream().noneMatch(inner -> contains(inner, each.span())))
        .filter(each -> symbols.isSymbol(each.text()))
        .filter(each -> !code.exempt().containsKey(each.text()))
        .filter(each -> !symbols.declares(each.text()))
        .map(each ->
            new Finding(
                ID,
                each.span().file(),
                each.span().firstLine(),
                "symbol `"
                    + each.text()
                    + "` of `"
                    + requirement.id().value()
                    + "` is declared in no source root"))
        .distinct();
  }

  private static String name(Node capability) {
    String local = capability.id().local().orElse(capability.id().value());
    return local.substring(local.indexOf(':') + 1);
  }
}
