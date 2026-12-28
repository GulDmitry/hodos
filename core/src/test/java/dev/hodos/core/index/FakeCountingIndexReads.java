package dev.hodos.core.index;

import java.util.ArrayList;
import java.util.List;

final class FakeCountingIndexReads extends ForwardingIndexReads {

  private final IndexReads reads;
  private final List<Integer> blocksRead = new ArrayList<>();
  private int requirementRowsRead;
  private int headerEntriesRead;

  FakeCountingIndexReads(IndexReads reads) {
    super(reads);
    this.reads = reads;
  }

  List<Integer> blocksRead() {
    return blocksRead;
  }

  int headerEntriesRead() {
    return headerEntriesRead;
  }

  int requirementRowsRead() {
    return requirementRowsRead;
  }

  @Override
  public List<IndexNode> requirements(String afterId, int most) {
    List<IndexNode> rows = reads.requirements(afterId, most);
    requirementRowsRead += rows.size();
    return rows;
  }

  @Override
  public List<IndexNode> requirements(String store, String afterId, int most) {
    List<IndexNode> rows = reads.requirements(store, afterId, most);
    requirementRowsRead += rows.size();
    return rows;
  }

  @Override
  public PostingList postings(String word) {
    return new Counted(reads.postings(word));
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
      headerEntriesRead++;
      return list.blockMaxWeight(block);
    }

    @Override
    public int blockMinLength(int block) {
      headerEntriesRead++;
      return list.blockMinLength(block);
    }

    @Override
    public List<Posting> block(int block) {
      blocksRead.add(block);
      return list.block(block);
    }
  }
}
