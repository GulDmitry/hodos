package dev.hodos.adapter.profile.load;

import dev.hodos.core.profile.Namespace;
import dev.hodos.core.profile.ScopeRule;
import dev.hodos.core.profile.Source;
import java.util.List;
import java.util.Optional;
import tools.jackson.databind.JsonNode;

final class ScopeRules {

  private ScopeRules() {}

  static List<ScopeRule> scopes(JsonNode scopes) {
    return scopes.properties().stream()
        .map(scope ->
            new ScopeRule(
                scope.getKey(),
                text(scope.getValue().path("parent")),
                text(scope.getValue().path("from")),
                scope.getValue().path("export").asBoolean(true),
                source(scope.getValue().path("alias-from")),
                scope.getValue().path("under").valueStream().map(JsonNode::asString).toList()))
        .toList();
  }

  static List<Namespace> namespaces(JsonNode namespaces) {
    return namespaces.properties().stream()
        .map(namespace ->
            new Namespace(
                namespace.getKey(),
                namespace.getValue().path("declared-in").asString(),
                namespace.getValue().path("reach").asString(),
                source(namespace.getValue().path("prefixes-from"))))
        .toList();
  }

  private static Optional<Source> source(JsonNode source) {
    return source.isObject()
        ? Optional.of(new Source(source.path("file").asString(), source.path("path").asString()))
        : Optional.empty();
  }

  private static Optional<String> text(JsonNode node) {
    return node.isString() ? Optional.of(node.stringValue()) : Optional.empty();
  }
}
