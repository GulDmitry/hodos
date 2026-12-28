package dev.hodos.adapter.treesitter;

import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SourceQueries;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Reads a file once for every layer that asks: the first {@link #parse} reads it, later ones on the
 * same text get the same read and the answers of the queries already run. Closing a read leaves it
 * open; closing this frees them all.
 */
public final class SharedReads implements SourceQueries, AutoCloseable {

  private final SourceQueries reads;
  private final Map<String, Shared> held = new HashMap<>();

  public SharedReads(SourceQueries reads) {
    this.reads = reads;
  }

  @Override
  public Parsed parse(String language, String file, String text) {
    String key = language + '\0' + file;
    Shared known = held.get(key);
    if (known != null && known.text.equals(text)) {
      return known;
    }
    if (known != null) {
      known.parsed.close();
    }
    Shared fresh = new Shared(reads.parse(language, file, text), text);
    held.put(key, fresh);
    return fresh;
  }

  @Override
  public Result run(String language, String query, String file, String text) {
    return parse(language, file, text).run(query);
  }

  @Override
  public void close() {
    held.values().forEach(each -> each.parsed.close());
    held.clear();
  }

  private static final class Shared implements Parsed {

    private final Parsed parsed;
    private final String text;
    private final Map<String, Result> answers = new HashMap<>();

    Shared(Parsed parsed, String text) {
      this.parsed = parsed;
      this.text = text;
    }

    @Override
    public Result run(String query) {
      return answers.computeIfAbsent(query, parsed::run);
    }

    @Override
    public Optional<Span> parseError() {
      return parsed.parseError();
    }

    @Override
    public void close() {}
  }
}
