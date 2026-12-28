package dev.hodos.adapter.index;

import static dev.hodos.adapter.index.FolderTables.CAPABILITIES;
import static dev.hodos.adapter.index.FolderTables.EDGES_IN;
import static dev.hodos.adapter.index.FolderTables.EDGES_OUT;
import static dev.hodos.adapter.index.FolderTables.END;
import static dev.hodos.adapter.index.FolderTables.FILE_NODES;
import static dev.hodos.adapter.index.FolderTables.NODES;
import static dev.hodos.adapter.index.FolderTables.RAW_POSTINGS;
import static dev.hodos.adapter.index.FolderTables.REQUIREMENTS;
import static dev.hodos.adapter.index.FolderTables.ROUTES;
import static dev.hodos.adapter.index.FolderTables.STORE_REQUIREMENTS;
import static dev.hodos.adapter.index.FolderTables.TERMS;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.index.FlatSums;
import dev.hodos.core.index.IndexEdge;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.IndexStats;
import dev.hodos.core.index.IndexTerm;
import dev.hodos.core.index.Route;
import dev.hodos.core.index.Segment;
import dev.hodos.core.index.StoreFolders;
import java.util.Iterator;
import tools.jackson.databind.json.JsonMapper;

/** Streams segments and routes into the run sorters, one row a table entry, and sums them. */
final class SegmentFeed {

  private final RunSorters sorters;
  private final JsonMapper mapper = IndexJson.compact();
  private final FlatSums sums = new FlatSums();
  private int nodes;
  private long summed;

  SegmentFeed(RunSorters sorters) {
    this.sorters = sorters;
  }

  IndexStats feed(Iterator<Segment> segments, Iterator<Route> routes, IndexMeta meta) {
    while (segments.hasNext()) {
      Segment segment = segments.next();
      segment.nodes().forEach(this::node);
      segment.edges().forEach(this::edge);
      postings(segment);
      segment.declarations().forEach(this::term);
    }
    while (routes.hasNext()) {
      Route route = routes.next();
      sorters.add(ROUTES, route.glob() + END + route.capability(), "");
    }
    return sums.stats(nodes, summed, meta.hash());
  }

  private void node(IndexNode node) {
    String json = mapper.writeValueAsString(node);
    sorters.add(NODES, node.id(), json);
    sorters.add(FILE_NODES, node.span().file() + END + node.id(), json);
    if (node.kind() == NodeKind.REQUIREMENT) {
      sorters.add(REQUIREMENTS, node.id(), json);
      StoreFolders.of(node.span().file())
          .ifPresent(store -> sorters.add(STORE_REQUIREMENTS, store + END + node.id(), json));
    } else if (node.kind() == NodeKind.CAPABILITY) {
      sorters.add(CAPABILITIES, node.id(), json);
    }
    sums.add(node);
  }

  private void edge(IndexEdge edge) {
    String json = mapper.writeValueAsString(edge);
    sorters.add(EDGES_OUT, edge.from() + END + json, "");
    sorters.add(EDGES_IN, edge.to() + END + json, "");
  }

  private void postings(Segment segment) {
    segment
        .postings()
        .forEach((word, held) ->
            held.forEach((node, weight) ->
                sorters.add(
                    RAW_POSTINGS,
                    PostingBlocks.rawKey(word, node),
                    PostingBlocks.rawValue(weight, segment.lengths().getOrDefault(node, 0)))));
    nodes += segment.lengths().size();
    summed += segment.lengths().values().stream().mapToLong(Integer::longValue).sum();
  }

  private void term(IndexTerm term) {
    String json = mapper.writeValueAsString(term);
    TermWords.of(term)
        .forEach(word -> sorters.add(TERMS, word + END + term.name() + END + term.node(), json));
  }
}
