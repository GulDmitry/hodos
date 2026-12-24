package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class QualifyReferenceRecommender implements Recommender {

  private static final Evidence EVIDENCE =
      new Evidence(
          false,
          "the qualify-reference ablation of `hodos nav`; docs/research/format-profiles.md, Name"
              + " resolution, gives the direction");

  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    Map<String, SortedSet<String>> declaring = new TreeMap<>();
    tree.graph()
        .nodes()
        .forEach(node ->
            node.id()
                .local()
                .ifPresent(local ->
                    declaring
                        .computeIfAbsent(local, _ -> new TreeSet<>())
                        .add(node.span().file())));
    Map<String, List<Edge>> shared =
        tree.graph().edges().stream()
            .filter(edge ->
                edge.resolved()
                    && edge.to().local().filter(edge.reference()::equals).isPresent()
                    && declaring.getOrDefault(edge.reference(), new TreeSet<>()).size() > 1)
            .collect(
                Collectors.groupingBy(
                    edge -> edge.span().file() + "\n" + edge.to().value(),
                    TreeMap::new,
                    Collectors.toList()));
    return shared.values().stream()
        .map(edges ->
            qualified(edges, declaring.getOrDefault(edges.getFirst().reference(), new TreeSet<>())))
        .toList();
  }

  private static Recommendation qualified(List<Edge> edges, Set<String> declaring) {
    Edge first = edges.getFirst();
    String record = first.span().file();
    String owner = first.to().scope();
    String form = qualifier(owner, declaring) + " " + first.reference();
    return new Recommendation(
        "qualify-reference",
        List.of(record, first.to().value()),
        "write the "
            + edges.size()
            + " mentions of `"
            + first.reference()
            + "` in `"
            + record
            + "` as `"
            + form
            + "`: "
            + declaring.stream()
                .filter(file -> !file.equals(owner))
                .map(file -> "`" + file + "`")
                .collect(Collectors.joining(", "))
            + " declares `"
            + first.reference()
            + "` too",
        List.of(),
        EVIDENCE);
  }

  private static String qualifier(String owner, Set<String> declaring) {
    List<String> path = segments(owner);
    int folders = path.size() - 1;
    return Stream.concat(
            IntStream.rangeClosed(1, folders).mapToObj(n -> path.subList(folders - n, folders)),
            IntStream.rangeClosed(Math.min(2, path.size()), path.size())
                .mapToObj(n -> path.subList(path.size() - n, path.size())))
        .map(form -> String.join("/", form))
        .filter(form ->
            declaring.stream()
                .filter(file -> !file.equals(owner))
                .noneMatch(file ->
                    ("/" + String.join("/", segments(file)) + "/").contains("/" + form + "/")))
        .findFirst()
        .orElse(owner);
  }

  private static List<String> segments(String file) {
    return List.of(file.replaceFirst("\\.[^./]*$", "").split("/"));
  }
}
