package dev.hodos.adapter.profile.node;

import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Span;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.Table;
import java.util.List;

public record Built(NodeRule rule, Node node) {

  public boolean claims(Table table, List<Block> blocks) {
    Span span = node.span();
    return switch (rule.select().kind()) {
      case "table-row" ->
          table.rows().stream().anyMatch(row -> row.span().lastLine() == span.lastLine());
      case "field-table" ->
          blocks.stream()
              .filter(Table.class::isInstance)
              .filter(block -> block.span().file().equals(span.file()))
              .filter(block -> block.span().firstLine() > span.firstLine())
              .filter(block -> block.span().lastLine() <= span.lastLine())
              .findFirst()
              .map(table::equals)
              .orElse(false);
      case null, default -> false;
    };
  }
}
