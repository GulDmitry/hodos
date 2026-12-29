package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.tree.Glob;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class Routes {

  private static final Pattern SPACE = Pattern.compile("\\s+");
  private static final Pattern WRAP = Pattern.compile("^[`'\"(\\[{<]+|[`'\")\\]}>,;:.!?]+$");
  private static final Comparator<Ranked> ORDER =
      Comparator.comparing((Ranked ranked) -> ranked.glob().isEmpty())
          .thenComparing(Ranked::score, Comparator.reverseOrder())
          .thenComparing(Ranked::capability);

  private static final int CHUNK = 256;
  private static final int MIN_WINDOW = 64;
  private static final int WINDOW_FACTOR = 4;

  private final IndexReads reads;
  private final Synonyms synonyms;
  private final int top;
  private final int requirements;

  public Routes(IndexReads reads, int top, int requirements) {
    this.reads = reads;
    this.top = top;
    this.requirements = requirements;
    synonyms = new Synonyms(reads);
  }

  public String answer(String task) {
    return String.join("", lines(task, 0, top));
  }

  /**
   * Lines {@code from} to {@code from + most - 1} of the whole ranking, each ending in a newline.
   */
  public List<String> lines(String task, int from, int most) {
    if (reads.capabilities("", 1).isEmpty()) {
      return documents(task, from, most);
    }
    List<Route> routes = reads.routes("");
    List<String> paths =
        Arrays.stream(SPACE.split(task.strip()))
            .map(word -> WRAP.matcher(word).replaceAll(""))
            .map(word -> word.startsWith("./") ? word.substring(2) : word)
            .filter(word -> !word.isEmpty())
            .toList();
    Set<String> matched =
        routes.stream()
            .filter(route -> paths.stream().anyMatch(new Glob(route.glob())::matches))
            .map(Route::capability)
            .collect(Collectors.toCollection(TreeSet::new));
    if (reads.stats().stores().size() > 1 || matched.size() > 1) {
      return exhaustive(task, from, most, routes, paths);
    }
    return bounded(task, from, most, routes, paths, matched);
  }

  /**
   * The ranking read from the best nodes alone: the window of nodes grows until the capabilities
   * asked for are all in it and none can tie with a node past it.
   */
  private List<String> bounded(
      String task,
      int from,
      int most,
      List<Route> routes,
      List<String> paths,
      Set<String> matched) {
    List<String> words = synonyms.expanded(Words.of(task));
    int needed = Math.max(0, from + most - matched.size());
    int window = Math.max(MIN_WINDOW, (from + most) * WINDOW_FACTOR);
    while (true) {
      List<Map.Entry<String, Double>> got = Bm25.top(reads, words, window);
      Map<String, Double> scores = new HashMap<>();
      got.forEach(each -> scores.put(each.getKey(), each.getValue()));
      Found found = new Found();
      Map<String, Optional<IndexNode>> capabilityOfFile = new HashMap<>();
      boolean settled = needed == 0 && !got.isEmpty();
      for (Map.Entry<String, Double> each : got) {
        if (found.passed(each.getValue())) {
          settled = true;
          break;
        }
        capabilityOf(each.getKey(), capabilityOfFile)
            .ifPresent(capability -> found.add(capability, each.getValue()));
        found.reach(each.getValue(), matched, needed);
      }
      if (got.size() < window || settled) {
        return boundedLines(found, matched, from, most, routes, paths, scores);
      }
      window *= WINDOW_FACTOR;
    }
  }

  private List<String> boundedLines(
      Found found,
      Set<String> matched,
      int from,
      int most,
      List<Route> routes,
      List<String> paths,
      Map<String, Double> scores) {
    matched.forEach(
        id -> reads.node(id).ifPresent(capability -> found.add(capability, Double.NaN)));
    return found.nodes.values().stream()
        .sorted(
            Comparator.comparing((IndexNode capability) -> !matched.contains(capability.id()))
                .thenComparing(
                    capability -> found.best.getOrDefault(capability.id(), 0.0),
                    Comparator.reverseOrder())
                .thenComparing(IndexNode::id))
        .skip(from)
        .limit(most)
        .map(capability -> ranked(capability, routes, paths, scores).line(false))
        .toList();
  }

  private Optional<IndexNode> capabilityOf(
      String nodeId, Map<String, Optional<IndexNode>> capabilityOfFile) {
    return reads
        .node(nodeId)
        .map(node -> node.span().file())
        .flatMap(file ->
            capabilityOfFile.computeIfAbsent(
                file,
                name ->
                    reads.fileNodes(name).stream()
                        .filter(node -> node.kind() == NodeKind.CAPABILITY)
                        .findFirst()));
  }

  private List<String> exhaustive(
      String task, int from, int most, List<Route> routes, List<String> paths) {
    List<IndexNode> capabilities = capabilities();
    SortedMap<String, Double> scores = Bm25.scores(reads, synonyms.expanded(Words.of(task)));
    List<Ranked> found =
        capabilities.stream()
            .map(capability -> ranked(capability, routes, paths, scores))
            .filter(ranked -> !ranked.glob().isEmpty() || ranked.score() > 0)
            .toList();
    Map<String, Ranked> bestOfStore = new HashMap<>();
    found.stream()
        .filter(ranked -> !ranked.store().isEmpty())
        .forEach(ranked -> bestOfStore.merge(ranked.store(), ranked, Routes::better));
    boolean stores =
        capabilities.stream()
                .map(node -> StoreFolders.of(node.span().file()))
                .flatMap(Optional::stream)
                .distinct()
                .count()
            > 1;
    Comparator<Ranked> order =
        stores
            ? Comparator.comparing(
                    (Ranked ranked) -> bestOfStore.getOrDefault(ranked.store(), ranked), ORDER)
                .thenComparing(Ranked::store)
                .thenComparing(ORDER)
            : ORDER;
    return found.stream()
        .sorted(order)
        .skip(from)
        .limit(most)
        .map(ranked -> ranked.line(stores))
        .toList();
  }

  /** A tree that declares no capability: its documents rank in the capabilities' place. */
  private List<String> documents(String task, int from, int most) {
    SortedMap<String, Double> scores = Bm25.scores(reads, synonyms.expanded(Words.of(task)));
    Map<String, Double> best = new HashMap<>();
    scores.forEach((id, score) ->
        reads.node(id).ifPresent(node -> best.merge(node.span().file(), score, Math::max)));
    return best.entrySet().stream()
        .sorted(
            Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder())
                .thenComparing(Map.Entry::getKey))
        .flatMap(each -> documentLine(each.getKey(), scores).stream())
        .skip(from)
        .limit(most)
        .toList();
  }

  private Optional<String> documentLine(String file, Map<String, Double> scores) {
    List<IndexNode> nodes = reads.fileNodes(file);
    return nodes.stream()
        .filter(node -> node.kind() == NodeKind.DOCUMENT)
        .findFirst()
        .map(document ->
            document.id()
                + " search: "
                + nodes.stream()
                    .filter(node -> !node.equals(document) && scores.containsKey(node.id()))
                    .sorted(
                        Comparator.comparing(
                                (IndexNode node) -> scores.get(node.id()),
                                Comparator.reverseOrder())
                            .thenComparing(IndexNode::id))
                    .limit(requirements)
                    .map(IndexNode::id)
                    .collect(Collectors.joining(" "))
                + "\n");
  }

  private List<IndexNode> capabilities() {
    List<IndexNode> all = new ArrayList<>();
    List<IndexNode> chunk;
    do {
      chunk = reads.capabilities(all.isEmpty() ? "" : all.getLast().id(), CHUNK);
      all.addAll(chunk);
    } while (chunk.size() == CHUNK);
    return all;
  }

  private Ranked ranked(
      IndexNode capability, List<Route> routes, List<String> paths, Map<String, Double> scores) {
    String glob =
        routes.stream()
            .filter(route -> route.capability().equals(capability.id()))
            .map(Route::glob)
            .filter(each -> paths.stream().anyMatch(new Glob(each)::matches))
            .findFirst()
            .orElse("");
    List<IndexNode> file = reads.fileNodes(capability.span().file());
    double score =
        file.stream()
            .map(node -> scores.getOrDefault(node.id(), 0.0))
            .max(Comparator.naturalOrder())
            .orElse(0.0);
    List<String> best =
        file.stream()
            .filter(node -> node.kind() == NodeKind.REQUIREMENT)
            .sorted(
                Comparator.comparing(
                        (IndexNode node) -> scores.getOrDefault(node.id(), 0.0),
                        Comparator.reverseOrder())
                    .thenComparingInt(node -> node.span().firstLine())
                    .thenComparing(IndexNode::id))
            .limit(requirements)
            .map(IndexNode::id)
            .toList();
    return new Ranked(
        capability.id(), glob, score, best, StoreFolders.of(capability.span().file()).orElse(""));
  }

  private static Ranked better(Ranked first, Ranked second) {
    return ORDER.compare(first, second) <= 0 ? first : second;
  }

  private record Ranked(
      String capability, String glob, double score, List<String> best, String store) {

    String line(boolean named) {
      return capability
          + (glob.isEmpty() ? " search" : " governs " + glob)
          + (named && !store.isEmpty() ? " in " + store : "")
          + (best.isEmpty() ? "" : ": " + String.join(" ", best))
          + "\n";
    }
  }

  private static final class Found {

    private final Map<String, IndexNode> nodes = new LinkedHashMap<>();
    private final Map<String, Double> best = new LinkedHashMap<>();
    private double cutoff = Double.NaN;

    void add(IndexNode capability, double score) {
      nodes.putIfAbsent(capability.id(), capability);
      if (!Double.isNaN(score)) {
        best.putIfAbsent(capability.id(), score);
      }
    }

    boolean passed(double score) {
      return !Double.isNaN(cutoff) && score < cutoff;
    }

    void reach(double score, Set<String> matched, int needed) {
      if (Double.isNaN(cutoff)
          && best.keySet().stream().filter(id -> !matched.contains(id)).count() >= needed) {
        cutoff = score;
      }
    }
  }
}
