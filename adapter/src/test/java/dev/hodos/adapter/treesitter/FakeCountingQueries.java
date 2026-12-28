package dev.hodos.adapter.treesitter;

import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SourceQueries;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class FakeCountingQueries implements SourceQueries {

  private final List<String> parsedFiles = new ArrayList<>();
  private final List<String> queriedFiles = new ArrayList<>();
  private final List<String> queries = new ArrayList<>();
  private final List<String> closedFiles = new ArrayList<>();

  private final SourceQueries real = new TreeSitterQueries();

  List<String> parsedFiles() {
    return parsedFiles;
  }

  List<String> queriedFiles() {
    return queriedFiles;
  }

  List<String> queries() {
    return queries;
  }

  List<String> closedFiles() {
    return closedFiles;
  }

  @Override
  public Parsed parse(String language, String file, String text) {
    parsedFiles.add(file);
    return new Counted(file, real.parse(language, file, text));
  }

  @Override
  public Result run(String language, String query, String file, String text) {
    try (Parsed parsed = parse(language, file, text)) {
      return parsed.run(query);
    }
  }

  private final class Counted implements Parsed {

    private final String file;
    private final Parsed parsed;

    Counted(String file, Parsed parsed) {
      this.file = file;
      this.parsed = parsed;
    }

    @Override
    public Result run(String query) {
      queriedFiles.add(file);
      queries.add(query);
      return parsed.run(query);
    }

    @Override
    public Optional<Span> parseError() {
      return parsed.parseError();
    }

    @Override
    public void close() {
      closedFiles.add(file);
      parsed.close();
    }
  }
}
