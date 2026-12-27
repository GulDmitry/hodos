package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.page.Lines;
import java.util.List;
import java.util.Optional;

/** The ranked lines of a search, ranked again with a wider window only when a reader passes it. */
final class RankedLines implements Lines {

  private static final int FIRST_WINDOW = 16;
  private static final int WIDENING = 4;

  private final Search search;
  private final String query;
  private final Optional<NodeKind> kind;
  private List<IndexNode> ranked = List.of();
  private long window;
  private boolean whole;

  RankedLines(Search search, String query, Optional<NodeKind> kind) {
    this.search = search;
    this.query = query;
    this.kind = kind;
  }

  @Override
  public Optional<Line> after(String key) {
    int at = key.isEmpty() ? 0 : Integer.parseInt(key) + 1;
    while (ranked.size() <= at && !whole) {
      window = window == 0 ? FIRST_WINDOW : window * WIDENING;
      ranked = search.ranked(query, kind, window);
      whole = ranked.size() < window;
    }
    return at < ranked.size()
        ? Optional.of(
            new Line(
                Integer.toString(at),
                Search.line(ranked.get(at)),
                whole && at == ranked.size() - 1))
        : Optional.empty();
  }
}
