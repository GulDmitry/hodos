package dev.hodos.adapter.markdown;

import dev.hodos.core.model.Document;
import org.commonmark.parser.IncludeSourceSpans;
import org.commonmark.parser.Parser;

public final class MarkdownReader {

  private final Parser parser =
      Parser.builder().includeSourceSpans(IncludeSourceSpans.BLOCKS_AND_INLINES).build();

  public Document read(String path, String text) {
    Outline outline = new Outline();
    parser.parse(text).accept(outline);
    return new Document(path, outline.anchors(), outline.links());
  }
}
