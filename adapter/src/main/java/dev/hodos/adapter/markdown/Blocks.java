package dev.hodos.adapter.markdown;

import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.Cell;
import dev.hodos.core.tree.FencedBlock;
import dev.hodos.core.tree.FrontMatter;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Row;
import dev.hodos.core.tree.Table;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.commonmark.ext.front.matter.YamlFrontMatterBlock;
import org.commonmark.ext.front.matter.YamlFrontMatterNode;
import org.commonmark.ext.gfm.tables.TableBlock;
import org.commonmark.node.FencedCodeBlock;
import org.commonmark.node.IndentedCodeBlock;
import org.commonmark.node.Node;
import org.commonmark.node.Paragraph;

final class Blocks {

  private final Lines lines;
  private final Inlines inlines;

  Blocks(Lines lines, Inlines inlines) {
    this.lines = lines;
    this.inlines = inlines;
  }

  List<Block> of(Node parent, Span parentSpan) {
    return Lines.children(parent)
        .flatMap(child -> block(child, lines.of(child, parentSpan)))
        .toList();
  }

  private Stream<Block> block(Node node, Span span) {
    return switch (node) {
      case org.commonmark.node.Heading heading ->
          Stream.of(new Heading(heading.getLevel(), inlines.of(heading, span), span));
      case Paragraph paragraph -> Stream.of(new Passage(inlines.of(paragraph, span), span));
      case FencedCodeBlock fence ->
          Stream.of(new FencedBlock(fence.getInfo(), fence.getLiteral(), span));
      case IndentedCodeBlock code -> Stream.of(new FencedBlock("", code.getLiteral(), span));
      case org.commonmark.node.ListItem item -> Stream.of(new ListItem(of(item, span), span));
      case TableBlock table -> Stream.of(table(table, span));
      case YamlFrontMatterBlock front -> Stream.of(frontMatter(front, span));
      case null, default -> of(node, span).stream();
    };
  }

  private static FrontMatter frontMatter(YamlFrontMatterBlock front, Span span) {
    SortedMap<String, List<String>> fields = new TreeMap<>();
    Lines.children(front)
        .map(YamlFrontMatterNode.class::cast)
        .forEach(field -> fields.put(field.getKey(), field.getValues()));
    return new FrontMatter(fields, span);
  }

  private Table table(TableBlock table, Span span) {
    List<Row> rows =
        Lines.children(table)
            .flatMap(Lines::children)
            .map(row -> row(row, lines.of(row, span)))
            .toList();
    return new Table(rows.getFirst(), rows.subList(1, rows.size()), span);
  }

  private Row row(Node row, Span span) {
    return new Row(
        Lines.children(row).map(cell -> cell(cell, lines.of(cell, span))).toList(), span);
  }

  private Cell cell(Node cell, Span span) {
    return new Cell(inlines.of(cell, span), span);
  }
}
