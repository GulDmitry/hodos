package dev.hodos.adapter.profile.select;

import dev.hodos.core.graph.Node;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Plain;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public final class ListItemSelect implements Select {

  @Override
  public Stream<Node> nodes(NodeRule rule, List<Placed> placed) {
    return placed.stream()
        .filter(each -> each.under(rule.select().underHeading()))
        .flatMap(each -> items(each.block()))
        .map(item -> node(rule, item))
        .flatMap(Optional::stream);
  }

  private static Stream<ListItem> items(Block block) {
    return block instanceof ListItem item
        ? Stream.concat(Stream.of(item), item.blocks().stream().flatMap(ListItemSelect::items))
        : Stream.empty();
  }

  private static Optional<Node> node(NodeRule rule, ListItem item) {
    return item.blocks().stream()
        .filter(Passage.class::isInstance)
        .findFirst()
        .flatMap(passage ->
            Nodes.named(
                rule,
                item.span(),
                rule.pattern(),
                Plain.text(((Passage) passage).inlines()),
                Map.of()));
  }
}
