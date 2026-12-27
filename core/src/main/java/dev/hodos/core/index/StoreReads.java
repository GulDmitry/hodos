package dev.hodos.core.index;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The requirements of one store of an organization tree, read from the whole index by range. */
final class StoreReads extends ForwardingIndexReads {

  private static final int BATCH = 512;

  private final IndexReads reads;
  private final String store;

  StoreReads(IndexReads reads, String store) {
    super(reads);
    this.reads = reads;
    this.store = store;
  }

  @Override
  public List<IndexNode> requirements(String afterId, int most) {
    List<IndexNode> kept = new ArrayList<>();
    String after = afterId;
    int size = Math.min(BATCH, most);
    List<IndexNode> batch = reads.requirements(after, size);
    while (!batch.isEmpty() && kept.size() < most) {
      for (IndexNode node : batch) {
        if (kept.size() < most
            && StoreFolders.of(node.span().file()).filter(store::equals).isPresent()) {
          kept.add(node);
        }
      }
      after = batch.getLast().id();
      batch = reads.requirements(after, size);
    }
    return kept;
  }

  @Override
  public Optional<IndexStats> flatStats() {
    return Optional.empty();
  }
}
