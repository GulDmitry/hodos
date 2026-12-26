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

  private final Map<String, TSQuery> compiled = new HashMap<>();

  @Override
  public Result run(String language, String query, String file, String text) {
    TSLanguage grammar = grammar(language);
    try (TSParser parser = new TSParser()) {
      parser.setLanguage(grammar);
      TSTree tree = parser.parseString(null, text);
      TSNode root = tree.getRootNode();
      if (root.hasError()) {
        int line = firstError(root).getStartPoint().getRow() + 1;
        return new Result(List.of(), Optional.of(new Span(file, line, line)));
      }
      return new Result(
          matches(compiled(language, grammar, query), root, text, file), Optional.empty());
    }
  }

  private TSQuery compiled(String language, TSLanguage grammar, String name) {
    return compiled.computeIfAbsent(
        language + ":" + name, key -> new TSQuery(grammar, source(name)));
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
      default -> throw new IllegalArgumentException("no grammar for language " + language);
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
      throw new UncheckedIOException(failure);
    }
  }
}
