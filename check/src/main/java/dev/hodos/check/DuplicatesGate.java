package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class DuplicatesGate implements TreeGate {

  private static final String ID = "duplicates";
  private static final String TITLE = "title";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "it compares every requirement with every other requirement";
  }

  @Override
  public GateResult run(SpecTree tree) {
    List<Node> nodes = tree.graph().nodes();
    List<Node> requirements =
        nodes.stream().filter(node -> node.kind() == NodeKind.REQUIREMENT).toList();
    List<Statement> statements =
        requirements.stream()
            .map(requirement -> statement(tree, nodes, requirement))
            .filter(statement -> !statement.clauses().isEmpty())
            .toList();
    Stream<Finding> stated =
        Stream.<Function<Statement, Object>>of(Statement::title, Statement::scenarios)
            .flatMap(other ->
                statements.stream()
                    .collect(
                        Collectors.groupingBy(
                            statement -> List.of(statement.clauses(), other.apply(statement)),
                            LinkedHashMap::new,
                            Collectors.mapping(Statement::requirement, Collectors.toList())))
                    .values()
                    .stream())
            .filter(group -> group.size() > 1)
            .distinct()
            .map(group -> finding(group, "state the same clauses"));
    Map<List<String>, List<Node>> byTitle =
        requirements.stream()
            .filter(requirement -> requirement.fields().containsKey(TITLE))
            .collect(
                Collectors.groupingBy(
                    requirement ->
                        List.of(
                            requirement.id().scope(),
                            Clauses.normal(requirement.fields().getOrDefault(TITLE, ""))),
                    LinkedHashMap::new,
                    Collectors.toList()));
    Stream<Finding> titled =
        byTitle.values().stream()
            .filter(group -> group.size() > 1)
            .map(group ->
                finding(
                    group,
                    "of `"
                        + group.getFirst().id().scope()
                        + "` share the title `"
                        + group.getFirst().fields().getOrDefault(TITLE, "")
                        + "`"));
    return GateResult.of(
        Stream.concat(stated, titled)
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  // Two requirements sharing only a lead, under another title and with other scenarios, state
  // two rules: the lead's subject is the one its title names.
  private static Statement statement(SpecTree tree, List<Node> nodes, Node requirement) {
    Span span = requirement.span();
    Set<Integer> nested =
        nodes.stream()
            .map(Node::span)
            .filter(other -> other.file().equals(span.file()))
            .filter(other -> other.firstLine() > span.firstLine())
            .flatMap(other -> IntStream.rangeClosed(other.firstLine(), other.lastLine()).boxed())
            .collect(Collectors.toSet());
    Map<Boolean, Set<Integer>> lines =
        IntStream.rangeClosed(span.firstLine(), span.lastLine())
            .boxed()
            .collect(Collectors.partitioningBy(nested::contains, Collectors.toSet()));
    Set<String> named = named(requirement);
    Function<Set<Integer>, SortedSet<String>> clauses =
        owned ->
            tree.document(span.file())
                .map(document -> Clauses.of(document, owned, named))
                .orElseGet(TreeSet::new);
    return new Statement(
        requirement,
        clauses.apply(lines.getOrDefault(false, Set.of())),
        Clauses.normal(requirement.fields().getOrDefault(TITLE, "")),
        clauses.apply(lines.getOrDefault(true, Set.of())));
  }

  private static Set<String> named(Node requirement) {
    String local = requirement.id().local().orElse("");
    return Stream.concat(
            Stream.of(local.substring(local.lastIndexOf(':') + 1)),
            requirement.fields().values().stream())
        .map(Clauses::normal)
        .collect(Collectors.toSet());
  }

  private static Finding finding(List<Node> group, String problem) {
    Node first = group.getFirst();
    return new Finding(
        ID,
        first.span().file(),
        first.span().firstLine(),
        "requirements "
            + group.stream()
                .map(node -> "`" + node.id().value() + "`")
                .collect(Collectors.joining(", "))
            + " "
            + problem);
  }

  private record Statement(
      Node requirement, SortedSet<String> clauses, String title, SortedSet<String> scenarios) {}
}
