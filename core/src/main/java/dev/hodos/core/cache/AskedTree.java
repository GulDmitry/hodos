package dev.hodos.core.cache;

import dev.hodos.core.port.ForwardingSpecTree;
import dev.hodos.core.port.SpecPage;
import dev.hodos.core.port.SpecTree;
import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentSkipListMap;

public final class AskedTree extends ForwardingSpecTree {

  private final SortedMap<String, Boolean> asked = new ConcurrentSkipListMap<>();

  public AskedTree(SpecTree tree) {
    super(tree);
  }

  public SortedMap<String, Boolean> asked() {
    return Collections.unmodifiableSortedMap(new TreeMap<>(asked));
  }

  @Override
  public boolean holds(String path) {
    boolean held = super.holds(path);
    asked.put(path, held);
    return held;
  }

  @Override
  public SpecPage page(String path) {
    SpecPage page = super.page(path);
    asked.put(path, super.holds(path));
    return page;
  }
}
