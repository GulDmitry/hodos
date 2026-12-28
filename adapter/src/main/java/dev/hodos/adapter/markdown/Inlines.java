package dev.hodos.adapter.markdown;

import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.Inline;
import dev.hodos.core.tree.Link;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.commonmark.node.HardLineBreak;
import org.commonmark.node.HtmlInline;
import org.commonmark.node.Image;
import org.commonmark.node.Node;
import org.commonmark.node.SoftLineBreak;

final class Inlines {

  private static final Pattern BREAK = Pattern.compile("(?i)<br\\s*/?>");

  private final Lines lines;

  Inlines(Lines lines) {
    this.lines = lines;
  }

  List<Inline> of(Node parent, Span parentSpan) {
    return Lines.children(parent)
        .flatMap(child -> inline(child, lines.of(child, parentSpan)))
        .toList();
  }

  private Stream<Inline> inline(Node node, Span span) {
    return switch (node) {
      case org.commonmark.node.Text text -> Stream.of(new Text(text.getLiteral(), span));
      case org.commonmark.node.Code code -> Stream.of(new Code(code.getLiteral(), span));
      case org.commonmark.node.Link link ->
          Stream.of(new Link(link.getDestination(), of(link, span), span));
      case Image image -> Stream.of(new Link(image.getDestination(), of(image, span), span));
      case SoftLineBreak _ -> Stream.of(new Text("\n", span));
      case HardLineBreak _ -> Stream.of(new Text(Text.LINE_END, span));
      case HtmlInline html when BREAK.matcher(html.getLiteral()).matches() ->
          Stream.of(new Text(Text.LINE_END, span));
      case null, default -> of(node, span).stream();
    };
  }
}
