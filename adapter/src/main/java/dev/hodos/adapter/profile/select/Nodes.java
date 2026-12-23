package dev.hodos.adapter.profile.select;

import dev.hodos.adapter.profile.text.Groups;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Span;
import dev.hodos.core.profile.NodeRule;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

final class Nodes {

  private static final String LAYER = "spec";
  private static final String TITLE = "title";

  private Nodes() {}

  static Optional<Node> named(
      NodeRule rule, Span span, Optional<String> pattern, String text, Map<String, String> fields) {
    return Groups.of(pattern, text)
        .flatMap(groups ->
            named(
                rule,
                span,
                pattern.isEmpty() ? Optional.of(text) : Optional.ofNullable(groups.get(TITLE)),
                Optional.ofNullable(groups.get("id")),
                text,
                fields));
  }

  private static Optional<Node> named(
      NodeRule rule,
      Span span,
      Optional<String> title,
      Optional<String> declared,
      String text,
      Map<String, String> fields) {
    SortedMap<String, String> all = new TreeMap<>(fields);
    title.ifPresent(written -> all.put(TITLE, written));
    CanonicalId id =
        declared
            .map(written -> CanonicalId.declared(span.file(), written))
            .orElseGet(() -> CanonicalId.slugged(span.file(), title.orElse(text)));
    return Optional.of(new Node(id, rule.kind(), LAYER, span, all))
        .filter(node -> node.id().local().filter(local -> !local.isEmpty()).isPresent());
  }

  static Optional<Node> identified(
      NodeRule rule, Span span, String id, Map<String, String> fields) {
    return Optional.of(id)
        .filter(written -> !written.isEmpty())
        .filter(written -> Groups.of(rule.id().pattern(), written).isPresent())
        .map(written ->
            new Node(
                CanonicalId.declared(span.file(), written),
                rule.kind(),
                LAYER,
                span,
                new TreeMap<>(fields)));
  }
}
