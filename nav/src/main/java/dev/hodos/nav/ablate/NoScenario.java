package dev.hodos.nav.ablate;

import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.Mutator;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

final class NoScenario implements Injector {

  @Override
  public String defect() {
    return "missing-scenario";
  }

  @Override
  public MutatedTree inject(SpecTree clean, Sample sample, Mutator mutator) {
    List<Node> scenarios =
        clean.graph().nodes().stream().filter(node -> node.kind() == NodeKind.SCENARIO).toList();
    List<Node> requirements =
        clean.graph().nodes().stream()
            .filter(node -> node.kind() == NodeKind.REQUIREMENT)
            .filter(node -> scenarios.stream().anyMatch(scenario -> within(scenario, node)))
            .toList();
    Rewrite rewrite = new Rewrite(clean, mutator);
    for (Node requirement : sample.of(requirements)) {
      List<Node> gone =
          scenarios.stream().filter(scenario -> within(scenario, requirement)).toList();
      for (Node scenario : gone) {
        Span span = scenario.span();
        IntStream.rangeClosed(span.firstLine(), span.lastLine())
            .forEach(line -> rewrite.line(span.file(), line, _ -> Optional.of("")));
      }
      rewrite.remove(gone::contains);
      rewrite.injected();
    }
    return rewrite.tree();
  }

  private static boolean within(Node scenario, Node requirement) {
    return scenario.span().file().equals(requirement.span().file())
        && scenario.span().firstLine() > requirement.span().firstLine()
        && scenario.span().firstLine() <= requirement.span().lastLine();
  }
}
