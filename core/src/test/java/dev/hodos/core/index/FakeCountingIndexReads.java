package dev.hodos.core.index;

import dev.hodos.core.graph.EdgeKind;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class FakeCountingIndexReads implements IndexReads {

  private final IndexReads reads;
  private final List<Integer> blocksRead = new ArrayList<>();

  FakeCountingIndexReads(IndexReads reads) {
    this.reads = reads;
  }

  List<Integer> blocksRead() {
    return blocksRead;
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
    return new Counted(reads.postings(word));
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

  private final class Counted implements PostingList {

    private final PostingList list;

    Counted(PostingList list) {
      this.list = list;
    }

    @Override
    public int count() {
      return list.count();
    }

    @Override
    public int blockCount() {
      return list.blockCount();
    }

    @Override
    public int blockMaxWeight(int block) {
      return list.blockMaxWeight(block);
    }

    @Override
    public int blockMinLength(int block) {
      return list.blockMinLength(block);
    }

    @Override
    public List<Posting> block(int block) {
      blocksRead.add(block);
      return list.block(block);
    }
  }
}
