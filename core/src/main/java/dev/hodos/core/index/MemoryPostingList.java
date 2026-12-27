package dev.hodos.core.index;

import java.util.List;

record MemoryPostingList(List<Posting> postings) implements PostingList {

  static final PostingList NONE = new MemoryPostingList(List.of());

  @Override
  public int count() {
    return postings.size();
  }

  @Override
  public int blockCount() {
    return (postings.size() + BLOCK - 1) / BLOCK;
  }

  @Override
  public int blockMaxWeight(int block) {
    return block(block).stream().mapToInt(Posting::weight).max().orElse(0);
  }

  @Override
  public int blockMinLength(int block) {
    return block(block).stream().mapToInt(Posting::length).min().orElse(0);
  }

  @Override
  public List<Posting> block(int block) {
    return postings.subList(block * BLOCK, Math.min(postings.size(), (block + 1) * BLOCK));
  }
}
