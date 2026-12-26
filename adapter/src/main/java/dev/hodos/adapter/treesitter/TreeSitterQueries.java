package dev.hodos.adapter.treesitter;

import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SourceQueries;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;
import org.treesitter.TSLanguage;
import org.treesitter.TSNode;
import org.treesitter.TSParser;
import org.treesitter.TSQuery;
import org.treesitter.TSQueryCapture;
import org.treesitter.TSQueryCursor;
import org.treesitter.TSQueryMatch;
import org.treesitter.TSTree;
import org.treesitter.TreeSitterJava;
import org.treesitter.TreeSitterPhp;
import org.treesitter.TreeSitterTypescript;

public final class TreeSitterQueries implements SourceQueries {

  private static final Pattern READONLY_FIRST =
      Pattern.compile("\\breadonly(\\s+)(public|protected|private)\\b");

  private final Map<String, TSQuery> compiled = new HashMap<>();

  @Override
  public Parsed parse(String language, String file, String source) {
    String text = "php".equals(language) ? visibilityFirst(source) : source;
    TSLanguage grammar = grammar(language);
    TSTree tree;
    try (TSParser parser = new TSParser()) {
      parser.setLanguage(grammar);
      tree = parser.parseString(null, text);
    }
    return new Read(new Source(file, text), tree, name -> compiled(language, grammar, name));
  }

  // tree-sitter-php 0.24.2, the newest release, reads only `private readonly`; PHP 8.1 accepts both
  // orders.
  // The swap keeps every byte offset and line, so spans stay true.
  private static String visibilityFirst(String source) {
    return READONLY_FIRST.matcher(source).replaceAll("$2$1readonly");
  }

  private TSQuery compiled(String language, TSLanguage grammar, String name) {
    return compiled.computeIfAbsent(language + ":" + name, _ -> new TSQuery(grammar, source(name)));
  }

  private static List<Match> matches(TSQuery query, TSNode root, String text, String file) {
    byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
    List<Match> matches = new ArrayList<>();
    try (TSQueryCursor cursor = new TSQueryCursor()) {
      cursor.exec(query, root, text);
      TSQueryMatch found = new TSQueryMatch();
      while (cursor.nextMatch(found)) {
        List<Capture> captures = new ArrayList<>();
        for (TSQueryCapture capture : found.getCaptures()) {
          TSNode node = capture.getNode();
          String captured =
              new String(
                  bytes,
                  node.getStartByte(),
                  node.getEndByte() - node.getStartByte(),
                  StandardCharsets.UTF_8);
          Span span =
              new Span(file, node.getStartPoint().getRow() + 1, node.getEndPoint().getRow() + 1);
          captures.add(new Capture(query.getCaptureNameForId(capture.getIndex()), captured, span));
        }
        matches.add(new Match(captures));
      }
    }
    return matches;
  }

  private static TSNode firstError(TSNode node) {
    for (int index = 0; index < node.getChildCount(); index++) {
      TSNode child = node.getChild(index);
      if (child.hasError()) {
        return firstError(child);
      }
    }
    return node;
  }

  private static TSLanguage grammar(String language) {
    return switch (language) {
      case "java" -> new TreeSitterJava();
      case "php" -> new TreeSitterPhp();
      case "typescript" -> new TreeSitterTypescript();
      case null, default ->
          throw new IllegalArgumentException("no grammar for language " + language);
    };
  }

  static String source(String name) {
    try (InputStream stream =
        TreeSitterQueries.class.getResourceAsStream("/queries/" + name + ".scm")) {
      if (stream == null) {
        throw new IllegalArgumentException("no query named " + name);
      }
      return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException failure) {
      throw new UncheckedIOException("Cannot read query " + name, failure);
    }
  }

  private record Source(String file, String text) {}

  private static final class Read implements Parsed {

    private final Source source;
    private final TSTree tree;
    private final Function<String, TSQuery> queries;

    Read(Source source, TSTree tree, Function<String, TSQuery> queries) {
      this.source = source;
      this.tree = tree;
      this.queries = queries;
    }

    @Override
    public Optional<Span> parseError() {
      TSNode root = tree.getRootNode();
      if (!root.hasError()) {
        return Optional.empty();
      }
      int line = firstError(root).getStartPoint().getRow() + 1;
      return Optional.of(new Span(source.file(), line, line));
    }

    @Override
    public Result run(String query) {
      Optional<Span> error = parseError();
      if (error.isPresent()) {
        return new Result(List.of(), error);
      }
      return new Result(
          matches(queries.apply(query), tree.getRootNode(), source.text(), source.file()),
          Optional.empty());
    }

    @Override
    public void close() {
      tree.close();
    }
  }
}
