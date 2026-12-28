package dev.hodos.adapter.markdown;

import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.NodeKind;
import java.util.EnumSet;
import java.util.Set;
import org.commonmark.parser.IncludeSourceSpans;
import org.commonmark.parser.Parser;

public final class MarkdownReader {

  private final Parser parser =
      Parser.builder().includeSourceSpans(IncludeSourceSpans.BLOCKS_AND_INLINES).build();

  public Set<NodeKind> kinds() {
    return EnumSet.of(NodeKind.DOCUMENT, NodeKind.SECTION);
  }

  public Fragment read(String path, String text) {
    Outline outline = new Outline(path);
    parser.parse(text).accept(outline);
    return outline.fragment(Math.max(1, (int) text.lines().count()));
  }
}
