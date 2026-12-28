package dev.hodos.core.port;

import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Optional;

/**
 * The syntax of one source file, as a named query over it reads it: the query is data kept beside
 * the program, named {@code <stack>/<name>}, and the language is the one it is written for. The
 * same text and query give equal matches. A file that does not parse is {@link Result#parseError},
 * never a partial answer. A capture holds the text of its node and the lines it covers. {@link
 * #parse} reads a file once; every query run on the returned {@link Parsed} shares that read, and
 * closing it frees it.
 */
@FunctionalInterface
public interface SourceQueries {

  Parsed parse(String language, String file, String text);

  default Result run(String language, String query, String file, String text) {
    try (Parsed parsed = parse(language, file, text)) {
      return parsed.run(query);
    }
  }

  interface Parsed extends AutoCloseable {

    Result run(String query);

    /** The first line the file fails to parse at, without running a query. */
    default Optional<Span> parseError() {
      return Optional.empty();
    }

    @Override
    void close();
  }

  record Capture(String name, String text, Span span) {}

  record Match(List<Capture> captures) {

    public Match {
      captures = List.copyOf(captures);
    }

    public Optional<Capture> first(String name) {
      return captures.stream().filter(each -> each.name().equals(name)).findFirst();
    }

    public List<Capture> all(String name) {
      return captures.stream().filter(each -> each.name().equals(name)).toList();
    }
  }

  record Result(List<Match> matches, Optional<Span> parseError) {

    public Result {
      matches = List.copyOf(matches);
    }
  }
}
