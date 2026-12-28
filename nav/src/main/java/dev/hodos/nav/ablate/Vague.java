package dev.hodos.nav.ablate;

import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.Mutator;
import dev.hodos.core.port.SpecTree;
import java.util.Optional;
import java.util.stream.IntStream;

final class Vague implements Injector {

  private static final String SHALL = " SHALL ";

  @Override
  public String defect() {
    return "vague-word";
  }

  @Override
  public MutatedTree inject(SpecTree clean, Sample sample, Mutator mutator) {
    Rewrite rewrite = new Rewrite(clean, mutator);
    for (Node node :
        sample.of(
            clean.graph().nodes().stream()
                .filter(node -> node.kind() == NodeKind.REQUIREMENT)
                .toList())) {
      if (IntStream.rangeClosed(node.span().firstLine(), node.span().lastLine())
          .anyMatch(at ->
              rewrite.line(
                  node.span().file(),
                  at,
                  line ->
                      Optional.of(line)
                          .filter(text -> text.contains(SHALL))
                          .map(text -> text.replaceFirst(SHALL, " SHALL quickly "))))) {
        rewrite.injected();
      }
    }
    return rewrite.tree();
  }
}
