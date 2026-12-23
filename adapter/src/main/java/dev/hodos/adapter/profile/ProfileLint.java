package dev.hodos.adapter.profile;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.UnknownKindException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.stream.IntStream;
import tools.jackson.databind.JsonNode;

final class ProfileLint {

  private static final String BY_PREFIX = "by-prefix";

  List<String> problems(JsonNode profile) {
    JsonNode namespaces = profile.path("namespaces");
    Run run = new Run(new LinkedHashSet<>(namespaces.propertyNames()));
    namespaces.properties().stream()
        .filter(namespace -> namespace.getValue().has("prefixes-from"))
        .forEach(namespace -> run.prefixed.add(namespace.getKey()));
    JsonNode files = profile.path("files");
    IntStream.range(0, files.size())
        .forEach(i ->
            run.pattern(
                PatternPlace.HEADER, files.path(i).path("header"), "/files/" + i + "/header"));
    JsonNode nodes = profile.path("nodes");
    IntStream.range(0, nodes.size()).forEach(i -> run.node(nodes.path(i), "/nodes/" + i));
    JsonNode mentions = profile.path("mentions");
    IntStream.range(0, mentions.size())
        .forEach(i -> run.mention(mentions.path(i), "/mentions/" + i));
    return run.unnamed();
  }

  private static final class Run {

    private final Set<String> declared;
    private final Set<String> named = new HashSet<>();
    private final Set<String> prefixed = new LinkedHashSet<>();
    private final List<String> problems = new ArrayList<>();

    Run(Set<String> declared) {
      this.declared = declared;
    }

    void node(JsonNode node, String at) {
      kind(NodeKind::named, node.path("kind").asString(), at + "/kind");
      pattern(PatternPlace.NODE, node.path("pattern"), at + "/pattern");
      pattern(PatternPlace.ID, node.path("id").path("pattern"), at + "/id/pattern");
      pattern(
          PatternPlace.NODE, node.path("id").path("heading-pattern"), at + "/id/heading-pattern");
      if (node.has("namespace")) {
        namespace(node.path("namespace").asString(), at + "/namespace");
      }
      node.path("fields")
          .properties()
          .forEach(field -> field(field.getValue(), at + "/fields/" + escaped(field.getKey())));
    }

    void mention(JsonNode mention, String at) {
      String namespace = mention.path("namespace").asString();
      boolean byPrefix = BY_PREFIX.equals(namespace);
      pattern(
          PatternPlace.MENTION,
          mention.path("pattern"),
          at + "/pattern",
          byPrefix ? List.of("prefix") : List.of());
      kind(EdgeKind::named, mention.path("edge").asString(), at + "/edge");
      if (byPrefix) {
        named.addAll(prefixed);
      } else {
        namespace(namespace, at + "/namespace");
      }
    }

    void pattern(PatternPlace place, JsonNode pattern, String where) {
      pattern(place, pattern, where, List.of());
    }

    private void pattern(PatternPlace place, JsonNode pattern, String where, List<String> needs) {
      if (pattern.isString()) {
        problems.addAll(place.problems(pattern.stringValue(), where, needs));
      }
    }

    List<String> unnamed() {
      declared.stream()
          .filter(namespace -> !named.contains(namespace))
          .forEach(namespace ->
              problems.add(
                  "/namespaces/"
                      + escaped(namespace)
                      + ": namespace `"
                      + namespace
                      + "` is named by no rule"));
      return problems;
    }

    private void field(JsonNode field, String at) {
      if (field.has("edge")) {
        kind(EdgeKind::named, field.path("edge").asString(), at + "/edge");
      }
      JsonNode targets = field.path("targets");
      if (targets.isString()) {
        kind(NodeKind::named, targets.stringValue(), at + "/targets");
      }
      for (int i = 0; i < targets.size(); i++) {
        kind(NodeKind::named, targets.path(i).asString(), at + "/targets/" + i);
      }
    }

    private void kind(BiConsumer<String, String> named, String kind, String where) {
      try {
        named.accept(kind, where);
      } catch (UnknownKindException e) {
        problems.add(e.getMessage());
      }
    }

    private void namespace(String namespace, String where) {
      named.add(namespace);
      if (!declared.contains(namespace)) {
        problems.add(
            where
                + ": namespace `"
                + namespace
                + "` is not declared; declared: "
                + String.join(", ", declared));
      }
    }

    private static String escaped(String key) {
      return key.replace("~", "~0").replace("/", "~1");
    }
  }
}
