package dev.hodos.check;

import dev.hodos.core.config.Navigability;
import dev.hodos.core.config.Reach;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class NavigabilityGate implements TreeGate {

  private static final String ID = "navigability";

  private final Reach reach;
  private final Navigability navigability;

  public NavigabilityGate(Reach reach) {
    this.reach = reach;
    this.navigability = reach.navigability();
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "it counts the links from the index to each requirement across pages";
  }

  @Override
  public GateResult run(SpecTree tree) {
    Graph graph = tree.graph();
    Set<String> documents = Depths.documents(graph);
    List<String> notices = new ArrayList<>();
    if (reach.index().isEmpty()) {
      notices.add("no index page is configured, so depth and fan-out are counted from the roots");
    }
    if (!tree.kinds().contains(NodeKind.REQUIREMENT)) {
      notices.add("the profile gives no requirements, so no requirement's depth was measured");
    }
    List<String> from = reach.index().isEmpty() ? reach.roots() : reach.index();
    from.stream()
        .filter(glob -> Depths.matching(List.of(glob), documents).isEmpty())
        .forEach(glob ->
            notices.add("`" + glob + "` matches no document, so nothing was measured from it"));
    List<String> starts = Depths.matching(from, documents);
    SortedMap<String, Set<String>> next =
        new Depths(new SiteRoutes(reach.siteRoot(), reach.siteUrls())).next(tree, documents);
    Stream<Finding> found =
        Stream.of(
                depths(graph, starts, Depths.walk(next, starts)),
                fanOut(graph, starts),
                ambiguous(graph))
            .flatMap(each -> each)
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line));
    return new GateResult(found.toList(), notices);
  }

  private static Stream<Finding> depths(
      Graph graph, List<String> starts, Map<String, Integer> depths) {
    String from = starts.stream().map(start -> "`" + start + "`").collect(Collectors.joining(", "));
    return graph.nodes().stream()
        .filter(node -> node.kind() == NodeKind.REQUIREMENT)
        .filter(node -> depths.getOrDefault(node.span().file(), 0) > 1)
        .map(node ->
            new Finding(
                ID,
                node.span().file(),
                node.span().firstLine(),
                "requirement `"
                    + node.id().value()
                    + "` is "
                    + depths.get(node.span().file())
                    + " links from the index "
                    + from));
  }

  private Stream<Finding> fanOut(Graph graph, List<String> starts) {
    Map<String, Set<String>> written = new TreeMap<>();
    links(graph)
        .filter(edge -> !edge.to().scope().equals(edge.span().file()))
        .forEach(edge ->
            written
                .computeIfAbsent(edge.span().file(), _ -> new TreeSet<>())
                .add(edge.to().scope()));
    return starts.stream()
        .map(page -> Map.entry(page, written.getOrDefault(page, Set.of()).size()))
        .filter(entry -> entry.getValue() > navigability.fanOut())
        .map(entry ->
            new Finding(
                ID,
                entry.getKey(),
                1,
                "index page `"
                    + entry.getKey()
                    + "` links "
                    + entry.getValue()
                    + " targets, past its fan-out budget of "
                    + navigability.fanOut()));
  }

  private static Stream<Edge> links(Graph graph) {
    return graph.edges().stream().filter(edge -> edge.kind() == EdgeKind.LINKS);
  }

  private static Stream<Finding> ambiguous(Graph graph) {
    Map<String, Map<String, List<Edge>>> texts = new TreeMap<>();
    links(graph)
        .filter(edge -> !edge.text().isBlank())
        .forEach(edge ->
            texts
                .computeIfAbsent(edge.span().file(), _ -> new TreeMap<>())
                .computeIfAbsent(spoken(edge.text()), _ -> new ArrayList<>())
                .add(edge));
    return texts.values().stream()
        .flatMap(page -> page.entrySet().stream())
        .flatMap(entry -> ambiguity(entry.getKey(), entry.getValue()).stream());
  }

  private static Optional<Finding> ambiguity(String text, List<Edge> links) {
    Set<String> files =
        links.stream()
            .map(edge -> "`" + edge.to().scope() + "`")
            .collect(Collectors.toCollection(TreeSet::new));
    Edge first =
        links.stream().min(Comparator.comparingInt(edge -> edge.span().firstLine())).orElseThrow();
    return Optional.of(files)
        .filter(each -> each.size() > 1)
        .map(each ->
            new Finding(
                ID,
                first.span().file(),
                first.span().firstLine(),
                "link text `"
                    + text
                    + "` leads to "
                    + each.size()
                    + " files on one page: "
                    + String.join(", ", each)));
  }

  private static String spoken(String text) {
    return text.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
  }
}
