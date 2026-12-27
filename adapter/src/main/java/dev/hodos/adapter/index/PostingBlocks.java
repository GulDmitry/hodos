package dev.hodos.adapter.index;

import dev.hodos.core.index.Posting;
import dev.hodos.core.index.PostingList;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * A word's postings on disk: one row a block of {@link PostingList#BLOCK} postings in node order,
 * then one header row with the count and each block's highest weight and shortest length. A search
 * reads the header, and a block only when it cannot skip it.
 */
final class PostingBlocks {

  private static final char BLOCK_MARK = '\u0001';
  private static final char HEADER_MARK = '\u0002';
  private static final char ENTRY = '\u001e';
  private static final char FIELD = '\u001f';
  private static final int DIGITS = 10;

  private PostingBlocks() {}

  /** A raw row is the word and the node, then the weight and the node's length. */
  static String rawKey(String word, String node) {
    return word + '\0' + node;
  }

  static String rawValue(int weight, int length) {
    return weight + "\t" + length;
  }

  /** The block and header rows of raw rows sorted by word and node, one block held at a time. */
  static Iterator<TableLines.Row> rows(Iterator<TableLines.Row> raw) {
    return new Blocks(raw);
  }

  static PostingList of(SortedTableReader table, String word) {
    Optional<String> header = table.get(word + HEADER_MARK);
    if (header.isEmpty()) {
      return new DiskPostingList(table, word, 0, new int[0], new int[0]);
    }
    String[] parts = header.get().split(String.valueOf(ENTRY), -1);
    int blocks = parts.length - 1;
    int[] max = new int[blocks];
    int[] min = new int[blocks];
    for (int i = 0; i < blocks; i++) {
      String[] pair = parts[i + 1].split(String.valueOf(FIELD), -1);
      max[i] = Integer.parseInt(pair[0]);
      min[i] = Integer.parseInt(pair[1]);
    }
    return new DiskPostingList(table, word, Integer.parseInt(parts[0]), max, min);
  }

  static boolean isBlockKey(String key) {
    return key.indexOf(BLOCK_MARK) >= 0;
  }

  static String wordOf(String blockKey) {
    return blockKey.substring(0, blockKey.indexOf(BLOCK_MARK));
  }

  static List<Posting> decode(String value) {
    List<Posting> postings = new ArrayList<>();
    for (String entry : value.split(String.valueOf(ENTRY), -1)) {
      String[] fields = entry.split(String.valueOf(FIELD), -1);
      postings.add(
          new Posting(fields[0], Integer.parseInt(fields[1]), Integer.parseInt(fields[2])));
    }
    return postings;
  }

  private static String blockKey(String word, int block) {
    String number = Integer.toString(block);
    return word + BLOCK_MARK + "0".repeat(DIGITS - number.length()) + number;
  }

  private static final class DiskPostingList implements PostingList {

    private final SortedTableReader table;
    private final String word;
    private final int count;
    private final int[] max;
    private final int[] min;

    DiskPostingList(SortedTableReader table, String word, int count, int[] max, int[] min) {
      this.table = table;
      this.word = word;
      this.count = count;
      this.max = max;
      this.min = min;
    }

    @Override
    public int count() {
      return count;
    }

    @Override
    public int blockCount() {
      return max.length;
    }

    @Override
    public int blockMaxWeight(int block) {
      return max[block];
    }

    @Override
    public int blockMinLength(int block) {
      return min[block];
    }

    @Override
    public List<Posting> block(int block) {
      return decode(table.get(blockKey(word, block)).orElseThrow());
    }
  }

  private static final class Blocks implements Iterator<TableLines.Row> {

    private final Iterator<TableLines.Row> raw;
    private final ArrayDeque<TableLines.Row> ready = new ArrayDeque<>();
    private final List<String> block = new ArrayList<>();
    private final StringBuilder header = new StringBuilder();
    private String word = "";
    private boolean holding;
    private int count;
    private int blocks;
    private int max;
    private int min;

    Blocks(Iterator<TableLines.Row> raw) {
      this.raw = raw;
    }

    @Override
    public boolean hasNext() {
      while (ready.isEmpty() && raw.hasNext()) {
        take(raw.next());
      }
      if (ready.isEmpty() && holding) {
        finishWord();
      }
      return !ready.isEmpty();
    }

    @Override
    public TableLines.Row next() {
      if (!hasNext()) {
        throw new NoSuchElementException("No row is left");
      }
      return ready.poll();
    }

    private void take(TableLines.Row row) {
      int cut = row.key().indexOf('\0');
      String own = row.key().substring(0, cut);
      if (holding && !word.equals(own)) {
        finishWord();
      }
      word = own;
      holding = true;
      int tab = row.value().indexOf('\t');
      int weight = Integer.parseInt(row.value().substring(0, tab));
      int length = Integer.parseInt(row.value().substring(tab + 1));
      block.add(row.key().substring(cut + 1) + FIELD + weight + FIELD + length);
      max = block.size() == 1 ? weight : Math.max(max, weight);
      min = block.size() == 1 ? length : Math.min(min, length);
      count++;
      if (block.size() == PostingList.BLOCK) {
        closeBlock();
      }
    }

    private void closeBlock() {
      if (block.isEmpty()) {
        return;
      }
      ready.add(
          new TableLines.Row(blockKey(word, blocks++), String.join(String.valueOf(ENTRY), block)));
      header.append(ENTRY).append(max).append(FIELD).append(min);
      block.clear();
    }

    private void finishWord() {
      closeBlock();
      ready.add(new TableLines.Row(word + HEADER_MARK, count + header.toString()));
      header.setLength(0);
      word = "";
      holding = false;
      count = 0;
      blocks = 0;
    }
  }
}
