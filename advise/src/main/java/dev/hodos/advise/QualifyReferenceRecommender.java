package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.graph.CanonicalId;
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
    Map<CanonicalId, String> files = new TreeMap<>();
    tree.graph()
        .nodes()
        .forEach(node -> {
          files.put(node.id(), node.span().file());
          node.id()
              .local()
              .ifPresent(local ->
                  declaring.computeIfAbsent(local, _ -> new TreeSet<>()).add(node.span().file()));
        });
    Map<String, List<Edge>> shared =
        tree.graph().edges().stream()
            .filter(edge ->
                edge.resolved()
                    && bare(edge)
                    && edge.to()
                        .local()
                        .filter(local -> declaring.getOrDefault(local, new TreeSet<>()).size() > 1)
                        .isPresent())
            .collect(
                Collectors.groupingBy(
                    edge -> edge.span().file() + "\n" + edge.to().value(),
                    TreeMap::new,
                    Collectors.toList()));
    return shared.values().stream()
        .map(edges -> {
          CanonicalId to = edges.getFirst().to();
          return qualified(
              edges,
              files.getOrDefault(to, to.scope()),
              declaring.getOrDefault(to.local().orElse(""), new TreeSet<>()));
        })
        .toList();
  }

  private static boolean bare(Edge edge) {
    String local = edge.to().local().orElse("");
    String reference = edge.reference();
    return (local.equals(reference) || local.endsWith(":" + reference))
        && edge.text().endsWith(reference)
        && edge.text()
            .substring(0, edge.text().length() - reference.length())
            .chars()
            .noneMatch(Character::isLetterOrDigit);
  }

  private static Recommendation qualified(List<Edge> edges, String owner, Set<String> declaring) {
    Edge first = edges.getFirst();
    String record = first.span().file();
    String form = qualifier(owner, declaring) + " " + first.text();
    return new Recommendation(
        "qualify-reference",
        List.of(record, first.to().value()),
        "write the "
            + edges.size()
            + " mentions of `"
            + first.text()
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
            + first.text()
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
