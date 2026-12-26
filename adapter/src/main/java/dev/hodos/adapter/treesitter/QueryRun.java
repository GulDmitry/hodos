package dev.hodos.adapter.treesitter;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SourceQueries;
import dev.hodos.core.port.SourceQueries.Match;
import dev.hodos.core.port.SourceQueries.Parsed;
import dev.hodos.core.port.SourceQueries.Result;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeSet;

final class QueryRun implements AutoCloseable {

  record Hit(String file, Match match) {}

  private final SourceQueries queries;
  private final SortedMap<String, String> sources;
  private final List<Diagnostic> diagnostics = new ArrayList<>();
  private final Set<String> unreadable = new TreeSet<>();
  private final Map<String, List<Hit>> done = new HashMap<>();
  private final Map<String, Map<String, Parsed>> read = new HashMap<>();

  QueryRun(SourceQueries queries, SortedMap<String, String> sources) {
    this.queries = queries;
    this.sources = sources;
  }

  List<Hit> hits(String language, String query) {
    return done.computeIfAbsent(language + ":" + query, key -> run(language, query));
  }

  private List<Hit> run(String language, String query) {
    List<Hit> hits = new ArrayList<>();
    read.computeIfAbsent(language, this::parseAll)
        .forEach((file, parsed) -> {
          Result result = parsed.run(query);
          result.parseError().ifPresent(span -> unparsed(file, span));
          result.matches().forEach(match -> hits.add(new Hit(file, match)));
        });
    return hits;
  }

  private Map<String, Parsed> parseAll(String language) {
    Map<String, Parsed> parsed = new LinkedHashMap<>();
    sources.forEach((file, text) -> {
      if (file.endsWith(extension(language))) {
        parsed.put(file, queries.parse(language, file, text));
      }
    });
    return parsed;
  }

  @Override
  public void close() {
    read.values().forEach(files -> files.values().forEach(Parsed::close));
    read.clear();
  }

  List<Diagnostic> diagnostics() {
    return List.copyOf(diagnostics);
  }

  private void unparsed(String file, Span span) {
    if (unreadable.add(file)) {
      diagnostics.add(new Diagnostic(Diagnostic.UNPARSED_SOURCE, file, List.of(span)));
    }
  }

  private static String extension(String language) {
    return switch (language) {
      case "java" -> ".java";
      case "php" -> ".php";
      default -> ".ts";
    };
  }
}
