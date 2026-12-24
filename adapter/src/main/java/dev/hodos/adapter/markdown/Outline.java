package dev.hodos.adapter.markdown;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.Code;
import org.commonmark.node.Heading;
import org.commonmark.node.HtmlBlock;
import org.commonmark.node.HtmlInline;
import org.commonmark.node.Image;
import org.commonmark.node.Link;
import org.commonmark.node.SourceSpan;
import org.commonmark.node.Text;

final class Outline extends AbstractVisitor {

  private static final String LAYER = "spec";

  private final String path;
  private final CanonicalId document;
  private final HeadingSlugs slugs = new HeadingSlugs();
  private final HtmlAnchors html = new HtmlAnchors();
  private final Destinations destinations;
  private final List<Node> sections = new ArrayList<>();
  private final List<Edge> edges = new ArrayList<>();
  private final List<Diagnostic> diagnostics = new ArrayList<>();

  Outline(String path) {
    super();
    this.path = path;
    document = new CanonicalId(path);
    destinations = new Destinations(path);
  }

  @Override
  public void visit(Heading heading) {
    sections.add(
        new Node(
            CanonicalId.declared(path, slugs.next(text(heading))),
            NodeKind.SECTION,
            LAYER,
            span(heading)));
    visitChildren(heading);
  }

  @Override
  public void visit(HtmlBlock block) {
    anchor(block.getLiteral(), block);
  }

  @Override
  public void visit(HtmlInline inline) {
    anchor(inline.getLiteral(), inline);
  }

  @Override
  public void visit(Link link) {
    follow(link.getDestination(), link);
    visitChildren(link);
  }

  @Override
  public void visit(Image image) {
    follow(image.getDestination(), image);
  }

  Fragment fragment(int lastLine) {
    List<Node> nodes = new ArrayList<>();
    nodes.add(new Node(document, NodeKind.DOCUMENT, LAYER, new Span(path, 1, lastLine)));
    nodes.addAll(sections);
    return new Fragment(nodes, edges, diagnostics);
  }

  private void anchor(String literal, org.commonmark.node.Node written) {
    for (String anchor : html.of(literal)) {
      sections.add(
          new Node(CanonicalId.declared(path, anchor), NodeKind.SECTION, LAYER, span(written)));
    }
  }

  private void follow(String destination, org.commonmark.node.Node written) {
    if (Destinations.isOutside(destination)) {
      return;
    }
    Span span = span(written);
    Optional<URI> target = destinations.resolve(destination);
    if (target.isEmpty()) {
      diagnostics.add(new Diagnostic("unfollowable-link", destination, List.of(span)));
    } else {
      edges.add(
          new Edge(
              document,
              EdgeKind.LINKS,
              Destinations.id(target.get()),
              span,
              destination,
              text(written)));
    }
  }

  private Span span(org.commonmark.node.Node node) {
    int line =
        node.getSourceSpans().stream().findFirst().map(SourceSpan::getLineIndex).orElse(0) + 1;
    return new Span(path, line, line);
  }

  private static String text(org.commonmark.node.Node node) {
    if (node instanceof Text text) {
      return text.getLiteral();
    }
    if (node instanceof Code code) {
      return code.getLiteral();
    }
    return Lines.children(node).map(Outline::text).collect(Collectors.joining());
  }
}
