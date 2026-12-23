package dev.hodos.adapter.markdown;

import dev.hodos.core.model.Link;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.Code;
import org.commonmark.node.Heading;
import org.commonmark.node.Image;
import org.commonmark.node.Node;
import org.commonmark.node.SourceSpan;
import org.commonmark.node.Text;

final class Outline extends AbstractVisitor {

  private final HeadingSlugs slugs = new HeadingSlugs();
  private final Set<String> anchors = new LinkedHashSet<>();
  private final List<Link> links = new ArrayList<>();

  @Override
  public void visit(Heading heading) {
    anchors.add(slugs.next(text(heading)));
    visitChildren(heading);
  }

  @Override
  public void visit(org.commonmark.node.Link link) {
    links.add(new Link(link.getDestination(), line(link)));
    visitChildren(link);
  }

  @Override
  public void visit(Image image) {
    links.add(new Link(image.getDestination(), line(image)));
  }

  Set<String> anchors() {
    return anchors;
  }

  List<Link> links() {
    return links;
  }

  private static String text(Node node) {
    if (node instanceof Text text) {
      return text.getLiteral();
    }
    if (node instanceof Code code) {
      return code.getLiteral();
    }
    return Stream.iterate(node.getFirstChild(), Objects::nonNull, Node::getNext)
        .map(Outline::text)
        .collect(Collectors.joining());
  }

  private static int line(Node node) {
    return node.getSourceSpans().stream().findFirst().map(SourceSpan::getLineIndex).orElse(0) + 1;
  }
}
