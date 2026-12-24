package dev.hodos.core.cache;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.DocumentTree;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

public final class AskedTree implements SpecTree {

  private final SpecTree tree;
  private final SortedMap<String, Boolean> asked = new TreeMap<>();

  public AskedTree(SpecTree tree) {
    this.tree = tree;
  }

  public SortedMap<String, Boolean> asked() {
    return Collections.unmodifiableSortedMap(new TreeMap<>(asked));
  }

  @Override
  public Graph graph() {
    return tree.graph();
  }

  @Override
  public boolean holds(String path) {
    boolean held = tree.holds(path);
    asked.put(path, held);
    return held;
  }

  @Override
  public Set<NodeKind> kinds() {
    return tree.kinds();
  }

  @Override
  public Optional<DocumentTree> document(String path) {
    return tree.document(path);
  }

  @Override
  public Optional<String> text(String path) {
    return tree.text(path);
  }

  @Override
  public SortedMap<String, String> aliases() {
    return tree.aliases();
  }
}
