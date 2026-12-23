package dev.hodos.adapter.markdown;

import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Header;
import java.util.List;
import java.util.Optional;
import org.commonmark.ext.front.matter.YamlFrontMatterExtension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.HtmlBlock;
import org.commonmark.node.Node;
import org.commonmark.parser.IncludeSourceSpans;
import org.commonmark.parser.Parser;

public final class DocumentTreeBuilder {

  private final Parser parser =
      Parser.builder()
          .extensions(List.of(TablesExtension.create(), YamlFrontMatterExtension.create()))
          .includeSourceSpans(IncludeSourceSpans.BLOCKS_AND_INLINES)
          .build();

  public DocumentTree read(String path, String text) {
    Node document = parser.parse(text);
    Lines lines = new Lines(path);
    Span whole = lines.of(document, new Span(path, 1, 1));
    Blocks blocks = new Blocks(lines, new Inlines(lines));
    return new DocumentTree(path, header(document, lines, whole), blocks.of(document, whole));
  }

  private static Optional<Header> header(Node document, Lines lines, Span whole) {
    if (document.getFirstChild() instanceof HtmlBlock html
        && html.getLiteral().startsWith("<!--")) {
      Span span = lines.of(html, whole);
      return Optional.of(new Header(html.getLiteral(), span)).filter(_ -> span.firstLine() == 1);
    }
    return Optional.empty();
  }
}
