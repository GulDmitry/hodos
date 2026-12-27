package dev.hodos.adapter.index;

import static dev.hodos.adapter.index.FolderTables.EDGES_OUT;
import static dev.hodos.adapter.index.FolderTables.END;
import static dev.hodos.adapter.index.FolderTables.META;
import static dev.hodos.adapter.index.FolderTables.NODES;
import static dev.hodos.adapter.index.FolderTables.POSTINGS;
import static dev.hodos.adapter.index.FolderTables.ROUTES;
import static dev.hodos.adapter.index.FolderTables.TERMS;

import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexEdge;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.IndexTerm;
import dev.hodos.core.index.Posting;
import dev.hodos.core.index.Postings;
import dev.hodos.core.index.Route;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

/** A complete index folder read into memory as one {@link Index}. */
final class WholeIndex {

  private final FolderTables tables;

  WholeIndex(FolderTables tables) {
    this.tables = tables;
  }

  Index read() {
    List<IndexNode> nodes =
        tables.all(NODES).stream().map(row -> tables.parse(row.value(), IndexNode.class)).toList();
    List<IndexEdge> edges =
        tables.all(EDGES_OUT).stream().map(row -> tables.edgeOf(row.key())).toList();
    List<IndexTerm> terms =
        tables.all(TERMS).stream()
            .filter(row -> row.key().startsWith(TermWords.of(term(row)).first() + END))
            .map(this::term)
            .toList();
    List<Route> routes =
        tables.all(ROUTES).stream().map(row -> FolderTables.routeOf(row.key())).toList();
    return new Index(
        nodes,
        edges,
        terms,
        postings(nodes),
        routes,
        tables.parse(tables.text(META), IndexMeta.class));
  }

  private Postings postings(List<IndexNode> nodes) {
    SortedMap<String, SortedMap<String, Integer>> words = new TreeMap<>();
    SortedMap<String, Integer> lengths = new TreeMap<>();
    nodes.forEach(node -> lengths.put(node.id(), 0));
    for (TableLines.Row row : tables.all(POSTINGS)) {
      if (PostingBlocks.isBlockKey(row.key())) {
        for (Posting posting : PostingBlocks.decode(row.value())) {
          words
              .computeIfAbsent(PostingBlocks.wordOf(row.key()), _ -> new TreeMap<>())
              .put(posting.node(), posting.weight());
          lengths.put(posting.node(), posting.length());
        }
      }
    }
    return new Postings(words, lengths);
  }

  private IndexTerm term(TableLines.Row row) {
    return tables.parse(row.value(), IndexTerm.class);
  }
}
