package dev.hodos.core.tree;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Span;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class DocumentTreeTest {

  @Test
  void everyNodeKeepsItsChildrenWhenTheirSourceChanges() {
    Span span = new Span("orders.md", 3, 3);
    List<Inline> inlines = new ArrayList<>(List.of(new Text("R1", span)));
    List<Cell> cells = new ArrayList<>(List.of(new Cell(List.of(new Text("R2", span)), span)));
    List<Row> rows = new ArrayList<>(List.of(new Row(List.of(), span)));
    List<Block> blocks = new ArrayList<>(List.of(new Passage(List.of(), span)));
    final Heading heading = new Heading(2, inlines, span);
    final Passage passage = new Passage(inlines, span);
    final Cell cell = new Cell(inlines, span);
    final Link link = new Link("rules.md", inlines, span);
    final Row row = new Row(cells, span);
    final Table table = new Table(row, rows, span);
    final ListItem item = new ListItem(blocks, span);
    List<String> tags = new ArrayList<>(List.of("billing"));
    SortedMap<String, List<String>> keys = new TreeMap<>(Map.of("tags", tags));
    final FrontMatter front = new FrontMatter(keys, span);
    final DocumentTree tree = new DocumentTree("orders.md", Optional.empty(), blocks);

    inlines.clear();
    cells.clear();
    rows.clear();
    blocks.clear();
    tags.clear();
    keys.clear();

    assertThat(heading.inlines()).containsExactly(new Text("R1", span));
    assertThat(passage.inlines()).containsExactly(new Text("R1", span));
    assertThat(cell.inlines()).containsExactly(new Text("R1", span));
    assertThat(link.inlines()).containsExactly(new Text("R1", span));
    assertThat(row.cells()).containsExactly(new Cell(List.of(new Text("R2", span)), span));
    assertThat(table.rows()).containsExactly(new Row(List.of(), span));
    assertThat(item.blocks()).containsExactly(new Passage(List.of(), span));
    assertThat(front.fields()).containsExactly(Map.entry("tags", List.of("billing")));
    assertThat(tree.blocks()).containsExactly(new Passage(List.of(), span));
  }
}
