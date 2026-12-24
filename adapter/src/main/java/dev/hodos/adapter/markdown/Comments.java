package dev.hodos.adapter.markdown;

import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Comment;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.HtmlBlock;
import org.commonmark.node.HtmlInline;
import org.commonmark.node.LinkReferenceDefinition;
import org.commonmark.node.Node;
import org.commonmark.parser.IncludeSourceSpans;
import org.commonmark.parser.Parser;

/** The comments of a Markdown page: HTML comments and link references labelled {@code //}. */
public final class Comments {

  private static final Pattern HTML = Pattern.compile("<!--(.*?)-->", Pattern.DOTALL);

  private final Parser parser =
      Parser.builder().includeSourceSpans(IncludeSourceSpans.BLOCKS_AND_INLINES).build();

  public List<Comment> of(String path, String text) {
    List<Node> held = new ArrayList<>();
    parser
        .parse(text)
        .accept(
            new AbstractVisitor() {
              @Override
              public void visit(HtmlBlock block) {
                held.add(block);
              }

              @Override
              public void visit(HtmlInline inline) {
                held.add(inline);
              }

              @Override
              public void visit(LinkReferenceDefinition definition) {
                held.add(definition);
              }
            });
    Lines lines = new Lines(path);
    Span page = new Span(path, 1, 1);
    return held.stream()
        .flatMap(node ->
            switch (node) {
              case HtmlBlock block -> html(lines.of(block, page), block.getLiteral());
              case HtmlInline inline -> html(lines.of(inline, page), inline.getLiteral());
              case LinkReferenceDefinition definition ->
                  "//".equals(definition.getLabel()) && definition.getTitle() != null
                      ? Stream.of(
                          new Comment(definition.getTitle().strip(), lines.of(definition, page)))
                      : Stream.empty();
              case null, default -> Stream.empty();
            })
        .toList();
  }

  private static Stream<Comment> html(Span span, String literal) {
    List<Comment> found = new ArrayList<>();
    Matcher comment = HTML.matcher(literal);
    while (comment.find()) {
      int start = span.firstLine() + newlines(literal.substring(0, comment.start()));
      int end = start + newlines(comment.group());
      found.add(new Comment(comment.group(1).strip(), new Span(span.file(), start, end)));
    }
    return found.stream();
  }

  private static int newlines(String text) {
    return (int) text.chars().filter(character -> character == '\n').count();
  }
}
