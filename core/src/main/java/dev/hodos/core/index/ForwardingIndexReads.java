package dev.hodos.core.index;

import dev.hodos.core.graph.EdgeKind;
import java.util.List;
import java.util.Optional;

// IndexReads names thirteen methods; a class that forwards them passes the limit.
@SuppressWarnings("PMD.TooManyMethods")
abstract class ForwardingIndexReads implements IndexReads {

  private final IndexReads reads;

  ForwardingIndexReads(IndexReads reads) {
    this.reads = reads;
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
  public List<IndexNode> requirements(String afterId, int most) {
    return reads.requirements(afterId, most);
  }

  @Override
  public List<IndexNode> requirements(String store, String afterId, int most) {
    return reads.requirements(store, afterId, most);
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
  public IndexStats stats() {
    return reads.stats();
  }

  @Override
  public Optional<IndexStats> flatStats() {
    return reads.flatStats();
  }
}
