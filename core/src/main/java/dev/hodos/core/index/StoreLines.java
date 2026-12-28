package dev.hodos.core.index;

import dev.hodos.core.page.Lines;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Optional;

/**
 * The flat index of a tree of several stores as lines: a heading line a store, then the lines of
 * that store's own flat index. A key is the store, a line feed and the requirement id, so a page
 * reads only the rows of the lines it prints.
 */
final class StoreLines implements Lines {

  private static final String KEY_BREAK = "\n";

  private final FlatIndex flat;
  private final IndexReads reads;
  private final NavigableSet<String> stores;
  private final Map<String, Lines> held = new HashMap<>();

  StoreLines(FlatIndex flat, IndexReads reads, NavigableSet<String> stores) {
    this.flat = flat;
    this.reads = reads;
    this.stores = stores;
  }

  @Override
  public Optional<Line> after(String key) {
    if (key.isEmpty()) {
      return stores.isEmpty() ? Optional.empty() : Optional.of(heading(stores.first()));
    }
    int cut = key.indexOf(KEY_BREAK);
    String store = key.substring(0, cut);
    Optional<Line> body =
        own(store).after(key.substring(cut + 1)).map(line -> inStore(store, line));
    if (body.isPresent()) {
      return body;
    }
    return Optional.ofNullable(stores.higher(store)).map(this::heading);
  }

  private Line heading(String store) {
    boolean last = stores.higher(store) == null && own(store).after("").isEmpty();
    return new Line(store + KEY_BREAK, "# " + store + "\n", last);
  }

  private Line inStore(String store, Line line) {
    return new Line(
        store + KEY_BREAK + line.key(), line.text(), line.last() && stores.higher(store) == null);
  }

  private Lines own(String store) {
    return held.computeIfAbsent(store, each -> flat.requirements(new StoreReads(reads, each), ""));
  }
}
