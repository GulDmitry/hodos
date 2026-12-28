package dev.hodos.nav;

import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.StoreFolders;
import dev.hodos.core.index.Summaries;
import dev.hodos.core.index.Summary;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.CaseException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * A way to compile the indexes of one organization tree: whole, one a layer, or one a store. A
 * store is the folder {@code <layer>/<name>/}, the layer being {@code business} or {@code
 * infrastructure}.
 */
public enum StoreArm {
  ONE_INDEX(0),
  TWO_LAYERS(1),
  PER_CONTEXT(2);

  private static final String SEPARATOR = "/";

  private static final int MIN_STORES = 2;

  private final int depth;

  StoreArm(int depth) {
    this.depth = depth;
  }

  public static Optional<StoreArm> of(Arm arm) {
    return Arrays.stream(values()).filter(each -> each.label().equals(arm.label())).findFirst();
  }

  public String label() {
    return name().toLowerCase(Locale.ROOT).replace('_', '-');
  }

  public List<Corpus> indexes(Corpus whole) {
    Set<String> stores = stores(whole);
    if (stores.size() < MIN_STORES) {
      throw new CaseException(
          "the arm `"
              + label()
              + "` compares stores, and the tree holds "
              + (stores.isEmpty() ? "none" : "one: `" + stores.iterator().next() + "`"));
    }
    List<String> keys = depth == 0 ? List.of("") : keys(stores);
    if (keys.size() < MIN_STORES && depth > 0) {
      throw new CaseException(
          "the arm `"
              + label()
              + "` splits by "
              + (depth == 1 ? "layer" : "store")
              + ", and the tree holds one: `"
              + keys.getFirst()
              + "`");
    }
    return keys.stream().map(key -> slice(whole, key)).toList();
  }

  private List<String> keys(Set<String> stores) {
    return stores.stream()
        .map(store -> String.join(SEPARATOR, List.of(store.split(SEPARATOR, -1)).subList(0, depth)))
        .distinct()
        .toList();
  }

  private static Set<String> stores(Corpus whole) {
    return whole.index().nodes().stream()
        .map(node -> StoreFolders.of(node.span().file()))
        .flatMap(Optional::stream)
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private Corpus slice(Corpus whole, String key) {
    StoreSlice tree =
        new StoreSlice(
            whole.tree(),
            depth == 0
                ? _ -> true
                : file ->
                    StoreFolders.of(file)
                        .filter(held -> (held + SEPARATOR).startsWith(key + SEPARATOR))
                        .isPresent());
    return new Corpus(
        key.isEmpty() ? whole.name() : whole.name() + SEPARATOR + key,
        new IndexCompiler(new Summary(whole.caps().summaryChars()))
            .compile(tree, whole.index().meta()),
        tree,
        whole.caps(),
        Optional.empty(),
        whole.dense(),
        new Summaries(List.of()),
        new Corpus.Concern(Optional.empty(), whole.concern().rule()));
  }
}
