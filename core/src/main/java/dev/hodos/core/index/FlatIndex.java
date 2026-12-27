package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.page.Tokens;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class FlatIndex {

  private static final int LINE_MARKS = 2;
  private static final int MIN_STORES = 2;

  private final int cap;
  private final IndexShape shape;

  public FlatIndex(int cap) {
    this(cap, IndexShape.FULL);
  }

  public FlatIndex(int cap, IndexShape shape) {
    this.cap = cap;
    this.shape = shape;
  }

  public int cap() {
    return cap;
  }

  public String render(Index index) {
    List<IndexNode> requirements =
        index.nodes().stream().filter(node -> node.kind() == NodeKind.REQUIREMENT).toList();
    List<Prose> summaries = requirements.stream().map(shape::prose).toList();
    int budget =
        Tokens.chars(cap)
            - requirements.stream().mapToInt(node -> shape.name(node).length() + LINE_MARKS).sum()
            - headings(requirements).stream().mapToInt(String::length).sum();
    Summary cut = new Summary(level(summaries, budget));
    StringBuilder rendered = new StringBuilder();
    String heading = null;
    for (int at = 0; at < requirements.size(); at++) {
      IndexNode node = requirements.get(at);
      String capability = shape.capability(node);
      if (shape.grouped() && !capability.equals(heading)) {
        heading = capability;
        rendered.append(heading(capability));
      }
      rendered.append(line(shape.name(node), cut.cut(summaries.get(at)).orElse("")));
    }
    return rendered.toString();
  }

  private List<String> headings(List<IndexNode> requirements) {
    return shape.grouped()
        ? requirements.stream().map(shape::capability).distinct().map(FlatIndex::heading).toList()
        : List.of();
  }

  private static String heading(String capability) {
    return "## " + capability + "#requirement:\n";
  }

  /** One flat index a store, each under its own cap; empty for a tree of fewer than two stores. */
  public SortedMap<String, String> stores(Index index) {
    SortedMap<String, List<IndexNode>> grouped = new TreeMap<>();
    index
        .nodes()
        .forEach(node ->
            StoreFolders.of(node.span().file())
                .ifPresent(
                    store -> grouped.computeIfAbsent(store, _ -> new ArrayList<>()).add(node)));
    SortedMap<String, String> flats = new TreeMap<>();
    if (grouped.size() >= MIN_STORES) {
      grouped.forEach((store, nodes) ->
          flats.put(
              store,
              render(
                  new Index(
                      nodes, List.of(), List.of(), index.postings(), List.of(), index.meta()))));
    }
    return flats;
  }

  public String renderAll(Index index) {
    SortedMap<String, String> flats = stores(index);
    return flats.isEmpty()
        ? render(index)
        : flats.entrySet().stream()
            .map(flat -> "# " + flat.getKey() + "\n" + flat.getValue())
            .collect(Collectors.joining());
  }

  public Optional<String> overAny(Index index) {
    SortedMap<String, String> flats = stores(index);
    return (flats.isEmpty() ? List.of(render(index)) : List.copyOf(flats.values()))
        .stream().map(this::over).flatMap(Optional::stream).findFirst();
  }

  public Optional<String> over(String flat) {
    int tokens = Tokens.of(flat);
    return tokens > cap
        ? Optional.of("the flat index holds " + tokens + " tokens, over its cap of " + cap)
        : Optional.empty();
  }

  private static int level(List<Prose> summaries, int budget) {
    List<Integer> lengths = summaries.stream().map(summary -> summary.text().length()).toList();
    int low = 0;
    int high = lengths.stream().mapToInt(Integer::intValue).max().orElse(0);
    while (low < high) {
      int middle = (low + high + 1) / 2;
      if (lengths.stream().mapToInt(each -> Math.min(each, middle)).sum() <= budget) {
        low = middle;
      } else {
        high = middle - 1;
      }
    }
    return low;
  }

  private static String line(String id, String summary) {
    return summary.isEmpty() ? id + "\n" : id + " " + summary + "\n";
  }
}
