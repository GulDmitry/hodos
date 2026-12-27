package dev.hodos.core.index;

import java.util.List;

/**
 * One word's postings in node-id order, cut into blocks of {@link #BLOCK}. A block names its
 * highest weight and shortest length so a search can skip it without reading it.
 */
public interface PostingList {

  int BLOCK = 128;

  int count();

  int blockCount();

  int blockMaxWeight(int block);

  int blockMinLength(int block);

  List<Posting> block(int block);
}
