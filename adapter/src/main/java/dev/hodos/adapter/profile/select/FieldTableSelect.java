package dev.hodos.adapter.profile.select;

import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Span;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Plain;
import dev.hodos.core.tree.Row;
import dev.hodos.core.tree.Table;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

public final class FieldTableSelect implements Select {

  private static final int PAIR = 2;

  @Override
  public Stream<Node> nodes(NodeRule rule, List<Placed> placed) {
    Set<Heading> claimed = new HashSet<>();
    return placed.stream()
        .filter(each -> each.block() instanceof Table && each.under(rule.select().underHeading()))
        .flatMap(each ->
            each.nearest().filter(claimed::add).stream()
                .map(heading -> node(rule, heading, (Table) each.block(), placed)))
        .flatMap(Optional::stream);
  }

  private static Optional<Node> node(
      NodeRule rule, Heading heading, Table table, List<Placed> placed) {
    Map<String, String> fields = new HashMap<>();
    for (Row row : table.rows()) {
      if (row.cells().size() >= PAIR) {
        fields.put(
            Plain.text(row.cells().get(0).inlines()), Plain.text(row.cells().get(1).inlines()));
      }
    }
    Span span =
        new Span(
            heading.span().file(), heading.span().firstLine(), Placed.sectionEnd(placed, heading));
    return Nodes.named(
        rule, span, rule.id().headingPattern(), Plain.text(heading.inlines()), fields);
  }
}
