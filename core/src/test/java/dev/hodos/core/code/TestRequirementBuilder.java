package dev.hodos.core.code;

import dev.hodos.core.config.SourceCode;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SourceMentions.SourceMention;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

final class TestRequirementBuilder {

  private TestRequirementBuilder() {}

  static Node requirement(String id) {
    return new Node(
        CanonicalId.namespaced("specs/shop.md", "requirement", id),
        NodeKind.REQUIREMENT,
        "spec",
        new Span("specs/shop.md", 3, 9));
  }

  static CodeFacts mentioning(String id, String namespace, Span at) {
    return new CodeFacts(
        new FakeSymbols(Set.of(), Map.of(), Set.of(), true),
        new SourceCode(List.of("src"), new TreeMap<>(), new TreeMap<>()),
        () -> List.of(new SourceMention(id, namespace, at, "Cart")));
  }

  static Graph coded(CodeFacts facts, Node... declared) {
    return facts.coded(new Graph(List.of(declared), List.of(), List.of()), _ -> Optional.empty());
  }
}
