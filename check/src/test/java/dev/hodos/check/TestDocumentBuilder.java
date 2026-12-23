package dev.hodos.check;

import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.Cell;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.FencedBlock;
import dev.hodos.core.tree.FrontMatter;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Inline;
import dev.hodos.core.tree.Link;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Row;
import dev.hodos.core.tree.Table;
import dev.hodos.core.tree.Text;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

final class TestDocumentBuilder {

  private static final Pattern INLINE = Pattern.compile("`([^`]*)`|\\[([^]]*)]\\(([^)]*)\\)");

  private final String file;
  private final List<Block> blocks = new ArrayList<>();

  TestDocumentBuilder(String file) {
    this.file = file;
  }

  TestDocumentBuilder heading(int line, int level, String text) {
    blocks.add(new Heading(level, inlines(line, text), span(line, line)));
    return this;
  }

  TestDocumentBuilder passage(int line, String text) {
    blocks.add(new Passage(inlines(line, text), span(line, line)));
    return this;
  }

  TestDocumentBuilder item(int line, String text) {
    blocks.add(
        new ListItem(
            List.of(new Passage(inlines(line, text), span(line, line))), span(line, line)));
    return this;
  }

  TestDocumentBuilder fenced(int line, String text) {
    blocks.add(new FencedBlock("text", text, span(line, line + 2)));
    return this;
  }

  TestDocumentBuilder frontMatter(int line, String key, String value) {
    blocks.add(new FrontMatter(new TreeMap<>(Map.of(key, List.of(value))), span(line, line + 2)));
    return this;
  }

  TestDocumentBuilder table(int line, String head, String... rows) {
    int last = line + 1 + rows.length;
    blocks.add(
        new Table(
            row(line, head),
            IntStream.range(0, rows.length)
                .mapToObj(each -> row(line + 2 + each, rows[each]))
                .toList(),
            span(line, last)));
    return this;
  }

  DocumentTree build() {
    return new DocumentTree(file, Optional.empty(), blocks);
  }

  private Row row(int line, String cells) {
    return new Row(
        cells.isEmpty()
            ? List.of()
            : Arrays.stream(cells.split(" \\| ", -1))
                .map(cell -> new Cell(inlines(line, cell), span(line, line)))
                .toList(),
        span(line, line));
  }

  private List<Inline> inlines(int line, String text) {
    List<Inline> inlines = new ArrayList<>();
    Matcher matcher = INLINE.matcher(text);
    int at = 0;
    while (matcher.find()) {
      if (matcher.start() > at) {
        inlines.add(new Text(text.substring(at, matcher.start()), span(line, line)));
      }
      inlines.add(
          matcher.group(1) != null
              ? new Code(matcher.group(1), span(line, line))
              : new Link(
                  Objects.requireNonNullElse(matcher.group(3), ""),
                  inlines(line, Objects.requireNonNullElse(matcher.group(2), "")),
                  span(line, line)));
      at = matcher.end();
    }
    if (at < text.length()) {
      inlines.add(new Text(text.substring(at), span(line, line)));
    }
    return inlines;
  }

  private Span span(int first, int last) {
    return new Span(file, first, last);
  }
}
