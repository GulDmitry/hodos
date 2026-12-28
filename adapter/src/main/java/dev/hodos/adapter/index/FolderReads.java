package dev.hodos.adapter.index;

import static dev.hodos.adapter.index.FolderTables.CAPABILITIES;
import static dev.hodos.adapter.index.FolderTables.EDGES_IN;
import static dev.hodos.adapter.index.FolderTables.EDGES_OUT;
import static dev.hodos.adapter.index.FolderTables.END;
import static dev.hodos.adapter.index.FolderTables.FILE_NODES;
import static dev.hodos.adapter.index.FolderTables.NODES;
import static dev.hodos.adapter.index.FolderTables.POSTINGS;
import static dev.hodos.adapter.index.FolderTables.REQUIREMENTS;
import static dev.hodos.adapter.index.FolderTables.ROUTES;
import static dev.hodos.adapter.index.FolderTables.STATS;
import static dev.hodos.adapter.index.FolderTables.STORE_REQUIREMENTS;
import static dev.hodos.adapter.index.FolderTables.TERMS;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.index.IndexEdge;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.IndexReads;
import dev.hodos.core.index.IndexStats;
import dev.hodos.core.index.IndexTerm;
import dev.hodos.core.index.PostingList;
import dev.hodos.core.index.Route;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/** The lookups of a complete index folder; each reads the rows it needs and holds none. */
// IndexReads names thirteen methods; a class that implements them passes the limit.
@SuppressWarnings("PMD.TooManyMethods")
final class FolderReads implements IndexReads {

  private static final Comparator<IndexEdge> EDGE_ORDER =
      Comparator.comparing(IndexEdge::from)
          .thenComparing(IndexEdge::kind)
          .thenComparing(IndexEdge::to)
          .thenComparing(IndexEdge::span)
          .thenComparing(IndexEdge::text)
          .thenComparing(IndexEdge::resolved);

  private final FolderTables tables;

  FolderReads(FolderTables tables) {
    this.tables = tables;
  }

  @Override
  public Optional<IndexNode> node(String id) {
    return tables.table(NODES).get(id).map(json -> tables.parse(json, IndexNode.class));
  }

  @Override
  public List<IndexEdge> edges(String id, Optional<EdgeKind> kind, int from, int most) {
    String prefix = id + END;
    Function<String, List<IndexEdge>> leaving =
        name -> tables.under(name, prefix).stream().map(row -> tables.edgeOf(row.key())).toList();
    List<IndexEdge> own = new ArrayList<>(leaving.apply(EDGES_OUT));
    leaving.apply(EDGES_IN).stream().filter(edge -> !edge.from().equals(id)).forEach(own::add);
    return own.stream()
        .filter(edge -> kind.map(edge.kind()::equals).orElse(true))
        .sorted(EDGE_ORDER)
        .skip(from)
        .limit(most)
        .toList();
  }

  @Override
  public PostingList postings(String word) {
    return PostingBlocks.of(tables.table(POSTINGS), word);
  }

  @Override
  public List<IndexTerm> terms(String word) {
    return tables.under(TERMS, word + END).stream()
        .map(row -> tables.parse(row.value(), IndexTerm.class))
        .toList();
  }

  @Override
  public List<Route> routes(String pathPrefix) {
    return tables.under(ROUTES, pathPrefix).stream()
        .map(row -> FolderTables.routeOf(row.key()))
        .toList();
  }

  @Override
  public List<IndexNode> requirements(String afterId, int most) {
    return nodes(tables.after(REQUIREMENTS, afterId, most));
  }

  @Override
  public List<IndexNode> requirements(String store, String afterId, int most) {
    return nodes(tables.afterIn(STORE_REQUIREMENTS, store, afterId, most));
  }

  @Override
  public List<IndexNode> capabilities(String afterId, int most) {
    return nodes(tables.after(CAPABILITIES, afterId, most));
  }

  @Override
  public List<IndexNode> fileNodes(String file) {
    return nodes(tables.under(FILE_NODES, file + END));
  }

  @Override
  public IndexStats stats() {
    return tables.parse(tables.text(STATS), IndexStats.class);
  }

  private List<IndexNode> nodes(List<TableLines.Row> rows) {
    return rows.stream().map(row -> tables.parse(row.value(), IndexNode.class)).toList();
  }
}
