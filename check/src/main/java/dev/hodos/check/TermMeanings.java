package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Span;
import dev.hodos.core.graph.TermName;
import dev.hodos.core.index.StoreFolders;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class TermMeanings {

  private final List<Node> terms;
  private final String gate;

  TermMeanings(List<Node> terms, String gate) {
    this.terms =
        terms.stream().sorted(Comparator.comparing(Node::span).thenComparing(Node::id)).toList();
    this.gate = gate;
  }

  static String name(Node term) {
    String local = term.id().local().orElse(term.id().value());
    String namespace = TermName.NAMESPACE + ":";
    return local.startsWith(namespace) ? local.substring(namespace.length()) : local;
  }

  static Set<String> aliases(Node term) {
    return Arrays.stream(term.fields().getOrDefault("aliases", "").split(","))
        .map(String::strip)
        .filter(alias -> !alias.isEmpty())
        .collect(Collectors.toCollection(TreeSet::new));
  }

  Map<String, SortedSet<String>> files() {
    return terms.stream()
        .flatMap(term ->
            Stream.concat(Stream.of(name(term)), aliases(term).stream())
                .map(word -> Map.entry(TermName.folded(word), term.span().file())))
        .collect(
            Collectors.groupingBy(
                Map.Entry::getKey,
                TreeMap::new,
                Collectors.mapping(Map.Entry::getValue, Collectors.toCollection(TreeSet::new))));
  }

  List<Finding> findings() {
    return terms.stream()
        .collect(
            Collectors.groupingBy(
                term -> StoreFolders.of(term.span().file()).orElse(""),
                TreeMap::new,
                Collectors.toList()))
        .values()
        .stream()
        .flatMap(scope -> new TermMeanings(scope, gate).meanings())
        .toList();
  }

  private Stream<Finding> meanings() {
    return Stream.concat(shared(), redefined());
  }

  private Stream<Finding> shared() {
    SortedMap<String, SortedSet<String>> owners =
        terms.stream()
            .flatMap(term ->
                Stream.concat(Stream.of(name(term)), aliases(term).stream())
                    .map(word -> Map.entry(TermName.folded(word), name(term))))
            .collect(
                Collectors.groupingBy(
                    Map.Entry::getKey,
                    TreeMap::new,
                    Collectors.mapping(
                        Map.Entry::getValue, Collectors.toCollection(TreeSet::new))));
    Map<String, Span> first =
        terms.stream()
            .flatMap(term ->
                Stream.concat(Stream.of(name(term)), aliases(term).stream())
                    .map(word -> Map.entry(TermName.folded(word), term.span())))
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (one, _) -> one));
    return owners.entrySet().stream()
        .filter(entry -> entry.getValue().size() > 1)
        .map(entry ->
            finding(
                first.getOrDefault(entry.getKey(), new Span("", 1, 1)),
                "word `"
                    + entry.getKey()
                    + "` names "
                    + entry.getValue().size()
                    + " terms: "
                    + entry.getValue().stream()
                        .map(term -> "`" + term + "`")
                        .collect(Collectors.joining(", "))));
  }

  private Stream<Finding> redefined() {
    Map<String, List<Node>> byName =
        terms.stream()
            .filter(term -> definition(term).isPresent())
            .collect(Collectors.groupingBy(TermMeanings::name, TreeMap::new, Collectors.toList()));
    return byName.entrySet().stream()
        .filter(entry ->
            entry.getValue().stream()
                    .map(TermMeanings::definition)
                    .flatMap(Optional::stream)
                    .distinct()
                    .count()
                > 1)
        .map(entry ->
            finding(
                entry.getValue().getFirst().span(),
                "term `"
                    + entry.getKey()
                    + "` is defined "
                    + entry.getValue().size()
                    + " times with other text: "
                    + entry.getValue().stream()
                        .map(term -> term.span().file() + ":" + term.span().firstLine())
                        .collect(Collectors.joining(", "))));
  }

  private static Optional<String> definition(Node term) {
    return Optional.ofNullable(term.fields().get("definition"))
        .map(String::strip)
        .filter(text -> !text.isEmpty());
  }

  private Finding finding(Span span, String message) {
    return new Finding(gate, span.file(), span.firstLine(), message);
  }
}
