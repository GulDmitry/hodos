package dev.hodos.nav.ablate;

import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.Mutator;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.FencedBlock;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;

final class Oversized implements Injector {

  private static final String FILLER = " This sentence adds words and no meaning.";
  private static final int FACTOR = 4;

  @Override
  public String defect() {
    return "oversized-node";
  }

  @Override
  public MutatedTree inject(SpecTree clean, Sample sample, Mutator mutator) {
    Rewrite rewrite = new Rewrite(clean, mutator);
    for (Node node :
        sample.of(
            clean.graph().nodes().stream()
                .filter(node -> node.kind() == NodeKind.REQUIREMENT)
                .filter(node -> prose(clean, node).isPresent())
                .toList())) {
      int lines = node.span().lastLine() - node.span().firstLine() + 1;
      if (rewrite.line(
          node.span().file(),
          prose(clean, node).getAsInt(),
          line -> Optional.of(line + FILLER.repeat(lines * FACTOR)))) {
        rewrite.injected();
      }
    }
    return rewrite.tree();
  }

  private static OptionalInt prose(SpecTree clean, Node node) {
    List<FencedBlock> fences =
        clean.document(node.span().file()).stream()
            .flatMap(document -> document.blocks().stream())
            .filter(FencedBlock.class::isInstance)
            .map(FencedBlock.class::cast)
            .toList();
    return IntStream.iterate(
            node.span().lastLine(), at -> at > node.span().firstLine(), at -> at - 1)
        .filter(at ->
            fences.stream()
                .noneMatch(
                    fence -> fence.span().firstLine() <= at && at <= fence.span().lastLine()))
        .findFirst();
  }
}
