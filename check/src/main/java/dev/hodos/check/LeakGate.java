package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class LeakGate implements Gate {

  private static final String ID = "leaks";

  private final String source;
  private final List<String> terms;

  public LeakGate(String source, List<String> terms) {
    this.source = source;
    this.terms =
        terms.stream()
            .map(term -> term.strip().toLowerCase(Locale.ROOT))
            .filter(term -> !term.isEmpty())
            .toList();
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (terms.isEmpty()) {
      return new GateResult(
          List.of(),
          List.of("the leak gate ran without terms: `" + source + "` holds none or is absent"));
    }
    return GateResult.of(
        tree.graph().nodes().stream()
            .filter(node -> node.kind() == NodeKind.DOCUMENT)
            .map(node -> node.span().file())
            .flatMap(path -> leaks(path, tree.text(path).stream().flatMap(String::lines).toList()))
            .toList());
  }

  private Stream<Finding> leaks(String path, List<String> lines) {
    return IntStream.range(0, lines.size())
        .boxed()
        .flatMap(at ->
            terms.stream()
                .filter(term -> lines.get(at).toLowerCase(Locale.ROOT).contains(term))
                .map(term ->
                    new Finding(
                        ID, path, at + 1, "term `" + term + "` of " + source + " is named")));
  }
}
