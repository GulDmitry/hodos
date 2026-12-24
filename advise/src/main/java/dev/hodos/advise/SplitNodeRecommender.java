package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Sentences.Sentence;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class SplitNodeRecommender implements Recommender {

  private static final String KIND = "split-node";
  private static final int SHOWN_WORDS = 4;
  private static final Evidence EVIDENCE =
      new Evidence(
          false,
          "the split-node ablation of `hodos nav`; docs/research/retrieval.md gives the direction");

  private final Predicate<Finding> exempt;

  // Shared rows come from the graph, not a finding, so `exempt` judges them as `size` findings.
  public SplitNodeRecommender(Predicate<Finding> exempt) {
    this.exempt = exempt;
  }

  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    List<Node> nodes = tree.graph().nodes();
    Stream<Recommendation> oversized =
        findings.stream()
            .filter(finding -> "size".equals(finding.gate()))
            .flatMap(finding ->
                measured(nodes, finding)
                    .flatMap(node -> divided(tree, nodes, node, finding))
                    .stream());
    return Stream.concat(oversized, shared(nodes)).toList();
  }

  private static Optional<Node> measured(List<Node> nodes, Finding finding) {
    return nodes.stream()
        .filter(node ->
            node.kind() == NodeKind.DOCUMENT
                ? finding.message().startsWith("page `" + node.span().file() + "`")
                : node.span().firstLine() == finding.line()
                    && finding.message().contains("`" + node.id().value() + "`"))
        .findFirst();
  }

  // A page's size counts every line, so its parts divide it; a node's leaves out its nested
  // nodes' lines, so only its own sentences do.
  private static Optional<Recommendation> divided(
      SpecTree tree, List<Node> nodes, Node node, Finding finding) {
    List<String> clears = List.of(finding.path() + ":" + finding.line() + ": " + finding.message());
    String subject = "`" + node.id().value() + "`";
    if (node.kind() == NodeKind.DOCUMENT) {
      List<Node> parts = Parts.of(nodes, node);
      String change =
          parts.stream().allMatch(part -> Parts.headed(tree, part))
              ? "move the parts of " + subject + " to pages of their own: "
              : "give each part of " + subject + " its own heading, one anchor each: ";
      return Optional.of(parts)
          .filter(Parts::apart)
          .map(_ -> recommendation(node, change + quoted(parts), clears));
    }
    List<String> openings =
        OwnSentences.of(tree, nodes, node).stream()
            .skip(1)
            .map(SplitNodeRecommender::opening)
            .toList();
    return openings.isEmpty()
        ? Optional.empty()
        : Optional.of(
            recommendation(
                node,
                "divide " + subject + " at its sentences opening " + String.join(", ", openings),
                clears));
  }

  private static String opening(Sentence sentence) {
    return "`"
        + sentence.words().stream().limit(SHOWN_WORDS).collect(Collectors.joining(" "))
        + " …`";
  }

  // `open` returns a node's lines, so requirements on the same lines come back only together.
  private Stream<Recommendation> shared(List<Node> nodes) {
    Map<Span, List<Node>> bySpan =
        nodes.stream()
            .filter(node -> node.kind() == NodeKind.REQUIREMENT)
            .collect(Collectors.groupingBy(Node::span, TreeMap::new, Collectors.toList()));
    return bySpan.values().stream()
        .filter(group -> group.size() > 1)
        .filter(group -> {
          Span span = group.getFirst().span();
          return !exempt.test(new Finding("size", span.file(), span.firstLine(), "shared lines"));
        })
        .map(group -> {
          String named = quoted(group);
          return new Recommendation(
              KIND,
              group.stream().map(node -> node.id().value()).toList(),
              "give each of " + named + " a row or heading of its own",
              List.of("`open` returns " + named + " only together"),
              EVIDENCE);
        });
  }

  private static Recommendation recommendation(Node node, String change, List<String> clears) {
    String target = node.kind() == NodeKind.DOCUMENT ? node.span().file() : node.id().value();
    return new Recommendation(KIND, List.of(target), change, clears, EVIDENCE);
  }

  private static String quoted(List<Node> nodes) {
    return nodes.stream()
        .map(node -> "`" + node.id().value() + "`")
        .collect(Collectors.joining(", "));
  }
}
