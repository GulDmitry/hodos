package dev.hodos.core.cache;

import dev.hodos.core.port.ForwardingSpecTree;
import dev.hodos.core.port.SpecTree;
import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;

public final class AskedTree extends ForwardingSpecTree {

  private final SortedMap<String, Boolean> asked = new TreeMap<>();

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
}
