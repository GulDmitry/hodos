package dev.hodos.core.index;

import dev.hodos.core.graph.EdgeKind;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The requirements of one store of an organization tree, read from the whole index by range. */
final class StoreReads implements IndexReads {

  private static final int BATCH = 512;

  private final IndexReads reads;
  private final String store;

  StoreReads(IndexReads reads, String store) {
    this.reads = reads;
    this.store = store;
  }

  @Override
  public List<IndexNode> requirements(String afterId, int most) {
    List<IndexNode> kept = new ArrayList<>();
    String after = afterId;
    List<IndexNode> batch = reads.requirements(after, BATCH);
    while (!batch.isEmpty() && kept.size() < most) {
      for (IndexNode node : batch) {
        if (kept.size() < most
            && StoreFolders.of(node.span().file()).filter(store::equals).isPresent()) {
          kept.add(node);
        }
      }
      after = batch.getLast().id();
      batch = reads.requirements(after, BATCH);
    }
    return kept;
  }

  @Override
  public Optional<IndexNode> node(String id) {
    return reads.node(id);
  }

  @Override
  public List<IndexEdge> edges(String id, Optional<EdgeKind> kind, int from, int most) {
    return reads.edges(id, kind, from, most);
  }

  @Override
  public PostingList postings(String word) {
    return reads.postings(word);
  }

  @Override
  public List<IndexTerm> terms(String word) {
    return reads.terms(word);
  }

  @Override
  public List<Route> routes(String pathPrefix) {
    return reads.routes(pathPrefix);
  }

  @Override
  public List<IndexNode> capabilities(String afterId, int most) {
    return reads.capabilities(afterId, most);
  }

  @Override
  public List<IndexNode> fileNodes(String file) {
    return reads.fileNodes(file);
  }

  @Override
  public Optional<IndexStats> flatStats() {
    return Optional.empty();
  }

  @Override
  public IndexStats stats() {
    return reads.stats();
  }
}
