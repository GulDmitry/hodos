package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class QualifyReferenceRecommender implements Recommender {

  private static final String KIND = "qualify-reference";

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
    SortedMap<String, String> aliases = tree.aliases();
    Map<String, String> scopes = new TreeMap<>();
    tree.graph().nodes().stream()
        .filter(node -> node.id().local().isPresent())
        .forEach(node -> scopes.putIfAbsent(node.span().file(), node.id().scope()));
    return Stream.concat(
            shared.values().stream().map(edges -> qualified(edges, files, declaring, aliases)),
            ambiguous(tree, file -> Optional.ofNullable(aliases.get(scopes.get(file)))))
        .toList();
  }

  private static Stream<Recommendation> ambiguous(
      SpecTree tree, Function<String, Optional<String>> alias) {
    Map<Span, Edge> unresolved = new HashMap<>();
    tree.graph().edges().stream()
        .filter(edge -> !edge.resolved() && bare(edge))
        .forEach(edge -> unresolved.putIfAbsent(edge.span(), edge));
    Map<String, List<Edge>> mentions = new TreeMap<>();
    Map<String, SortedSet<String>> candidates = new TreeMap<>();
    tree.graph().diagnostics().stream()
        .filter(diagnostic -> "ambiguous-reference".equals(diagnostic.code()))
        .forEach(diagnostic ->
            Optional.ofNullable(unresolved.get(diagnostic.spans().getFirst()))
                .ifPresent(edge -> {
                  String key = edge.span().file() + "\n" + edge.text();
                  mentions.computeIfAbsent(key, _ -> new ArrayList<>()).add(edge);
                  diagnostic.spans().stream()
                      .skip(1)
                      .forEach(span ->
                          candidates.computeIfAbsent(key, _ -> new TreeSet<>()).add(span.file()));
                }));
    return mentions.entrySet().stream()
        .map(entry ->
            candidates(
                entry.getValue(), candidates.getOrDefault(entry.getKey(), new TreeSet<>()), alias));
  }

  private static Recommendation candidates(
      List<Edge> edges, SortedSet<String> declaring, Function<String, Optional<String>> alias) {
    Edge first = edges.getFirst();
    return new Recommendation(
        KIND,
        List.of(first.span().file(), first.to().value()),
        "write each of the "
            + edges.size()
            + " mentions of `"
            + first.text()
            + "` in `"
            + first.span().file()
            + "` as the one it means: "
            + declaring.stream()
                .map(file ->
                    "`"
                        + form(file, declaring, alias.apply(file))
                        + " "
                        + first.text()
                        + "` for `"
                        + file
                        + "`")
                .collect(Collectors.joining(", ")),
        List.of(),
        EVIDENCE);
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

  private static Recommendation qualified(
      List<Edge> edges,
      Map<CanonicalId, String> files,
      Map<String, SortedSet<String>> all,
      SortedMap<String, String> aliases) {
    Edge first = edges.getFirst();
    CanonicalId to = first.to();
    String owner = files.getOrDefault(to, to.scope());
    SortedSet<String> declaring = all.getOrDefault(to.local().orElse(""), new TreeSet<>());
    String record = first.span().file();
    String form =
        form(owner, declaring, Optional.ofNullable(aliases.get(to.scope()))) + " " + first.text();
    return new Recommendation(
        KIND,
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

  private static String form(String owner, Set<String> declaring, Optional<String> alias) {
    return alias.orElseGet(() -> qualifier(owner, declaring));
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
