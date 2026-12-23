package dev.hodos.adapter.profile.select;

import dev.hodos.core.graph.Node;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.tree.FencedBlock;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public final class FencedSelect implements Select {

  @Override
  public Stream<Node> nodes(NodeRule rule, List<Placed> placed) {
    return placed.stream()
        .filter(
            each -> each.block() instanceof FencedBlock && each.under(rule.select().underHeading()))
        .map(each -> (FencedBlock) each.block())
        .map(fence ->
            Nodes.named(rule, fence.span(), rule.pattern(), fence.info().strip(), Map.of()))
        .flatMap(Optional::stream);
  }
}
