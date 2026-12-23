package dev.hodos.adapter.profile.mention;

import dev.hodos.adapter.profile.node.Built;
import dev.hodos.core.graph.Node;
import dev.hodos.core.profile.FieldRule;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Plain;
import dev.hodos.core.tree.Row;
import dev.hodos.core.tree.Table;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

final class FieldRows {

  private static final int PAIR = 2;

  Stream<FieldRow> rows(DocumentTree tree, List<Built> built, List<Node> nodes) {
    return tree.blocks().stream()
        .filter(Table.class::isInstance)
        .map(Table.class::cast)
        .flatMap(table ->
            owner(table, built, nodes, tree.blocks()).stream()
                .flatMap(owner ->
                    table.rows().stream()
                        .flatMap(row ->
                            field(owner.rule(), row).stream()
                                .map(field -> new FieldRow(owner, row, field)))));
  }

  private static Optional<Built> owner(
      Table table, List<Built> built, List<Node> nodes, List<Block> blocks) {
    return built.stream()
        .filter(each -> "field-table".equals(each.rule().select().kind()))
        .filter(each -> each.claims(table, blocks))
        .flatMap(each ->
            nodes.stream()
                .filter(node -> node.span().equals(each.node().span()))
                .map(node -> new Built(each.rule(), node)))
        .findFirst();
  }

  private static Optional<FieldRule> field(NodeRule rule, Row row) {
    if (row.cells().size() < PAIR) {
      return Optional.empty();
    }
    String name = Plain.text(row.cells().getFirst().inlines());
    return rule.fields().stream()
        .filter(field -> field.field().equals(name) && field.edge().isPresent())
        .findFirst();
  }
}
