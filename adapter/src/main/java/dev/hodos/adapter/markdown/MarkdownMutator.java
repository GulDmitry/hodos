package dev.hodos.adapter.markdown;

import dev.hodos.core.port.Mutator;
import dev.hodos.core.tree.DocumentTree;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.Link;
import org.commonmark.node.SourceSpan;
import org.commonmark.parser.IncludeSourceSpans;
import org.commonmark.parser.Parser;

public final class MarkdownMutator implements Mutator {

  private static final Pattern PIPE = Pattern.compile("(?<!\\\\)\\|");
  private static final Pattern MARKUP = Pattern.compile("[`*_]");

  private final Parser parser =
      Parser.builder().includeSourceSpans(IncludeSourceSpans.BLOCKS_AND_INLINES).build();
  private final DocumentTreeBuilder documents = new DocumentTreeBuilder();

  @Override
  public Optional<String> relink(String line, String reference, String destination) {
    return link(line, reference).flatMap(at -> relinked(line, at, reference, destination));
  }

  @Override
  public Optional<String> retext(String line, String reference, String text) {
    return link(line, reference)
        .map(at ->
            line.substring(0, at.labelStart()) + escaped(text) + line.substring(at.labelEnd()));
  }

  @Override
  public Optional<String> unlink(String line, String reference) {
    return link(line, reference)
        .map(at ->
            line.substring(0, at.start())
                + line.substring(at.labelStart(), at.labelEnd())
                + line.substring(at.end()));
  }

  @Override
  public Optional<String> retitle(String line, String title, String now) {
    String written = line.strip();
    if (written.startsWith("#")) {
      int at = line.lastIndexOf(title);
      return at < 0
          ? Optional.empty()
          : Optional.of(line.substring(0, at) + now + line.substring(at + title.length()));
    }
    if (!written.startsWith("|")) {
      return Optional.empty();
    }
    Matcher pipes = PIPE.matcher(line);
    int from = -1;
    while (pipes.find()) {
      if (from >= 0) {
        String cell = line.substring(from, pipes.start());
        if (MARKUP.matcher(cell).replaceAll("").strip().equals(title)) {
          return Optional.of(
              line.substring(0, from) + cell.replace(title, now) + line.substring(pipes.start()));
        }
      }
      from = pipes.end();
    }
    return Optional.empty();
  }

  @Override
  public String page(String title, String reference) {
    return "# " + title + "\n\n[" + escaped(title) + "](" + reference + ")\n";
  }

  @Override
  public Optional<DocumentTree> document(String path, String text) {
    return Optional.of(documents.read(path, text));
  }

  private Optional<Found> link(String line, String reference) {
    String written = line.stripLeading();
    int indent = line.length() - written.length();
    List<Link> links = new ArrayList<>();
    parser
        .parse(written)
        .accept(
            new AbstractVisitor() {
              @Override
              public void visit(Link link) {
                links.add(link);
                visitChildren(link);
              }
            });
    return links.stream()
        .filter(link -> link.getDestination().equals(reference))
        .filter(link -> !link.getSourceSpans().isEmpty())
        .findFirst()
        .map(link -> found(link, indent));
  }

  private static Found found(Link link, int indent) {
    SourceSpan whole = link.getSourceSpans().getFirst();
    int start = indent + whole.getColumnIndex();
    if (link.getFirstChild() == null || link.getFirstChild().getSourceSpans().isEmpty()) {
      return new Found(start, start + 1, start + 1, start + whole.getLength());
    }
    SourceSpan first = link.getFirstChild().getSourceSpans().getFirst();
    SourceSpan last = link.getLastChild().getSourceSpans().getLast();
    return new Found(
        start,
        indent + first.getColumnIndex(),
        indent + last.getColumnIndex() + last.getLength(),
        start + whole.getLength());
  }

  private static Optional<String> relinked(
      String line, Found at, String reference, String destination) {
    String tail = line.substring(at.labelEnd(), at.end());
    int found = tail.indexOf(reference);
    return found < 0
        ? Optional.empty()
        : Optional.of(
            line.substring(0, at.labelEnd())
                + tail.substring(0, found)
                + destination
                + tail.substring(found + reference.length())
                + line.substring(at.end()));
  }

  private static String escaped(String text) {
    return text.replace("[", "\\[").replace("]", "\\]");
  }

  private record Found(int start, int labelStart, int labelEnd, int end) {}
}
