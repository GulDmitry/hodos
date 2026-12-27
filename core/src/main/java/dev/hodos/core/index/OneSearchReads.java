package dev.hodos.core.index;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The reads of one search: a word's postings and the index's stats are read once however many
 * rounds ask for them, and no read outlives the search.
 */
final class OneSearchReads extends ForwardingIndexReads {

  private final IndexReads reads;
  private final Map<String, PostingList> lists = new HashMap<>();
  private final IndexStats stats;

  OneSearchReads(IndexReads reads) {
    super(reads);
    this.reads = reads;
    this.stats = reads.stats();
  }

  @Override
  public PostingList postings(String word) {
    return lists.computeIfAbsent(word, each -> new Remembered(reads.postings(each)));
  }

  @Override
  public IndexStats stats() {
    return stats;
  }

  private static final class Remembered implements PostingList {

    private final PostingList list;
    private final Map<Integer, Integer> weights = new HashMap<>();
    private final Map<Integer, Integer> lengths = new HashMap<>();
    private final Map<Integer, List<Posting>> blocks = new HashMap<>();

    Remembered(PostingList list) {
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
      return weights.computeIfAbsent(block, list::blockMaxWeight);
    }

    @Override
    public int blockMinLength(int block) {
      return lengths.computeIfAbsent(block, list::blockMinLength);
    }

    @Override
    public List<Posting> block(int block) {
      return blocks.computeIfAbsent(block, list::block);
    }
  }
}
