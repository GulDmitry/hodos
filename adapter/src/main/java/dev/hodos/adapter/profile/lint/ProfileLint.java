package dev.hodos.adapter.profile.lint;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.UnknownKindException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.stream.IntStream;
import tools.jackson.databind.JsonNode;

public final class ProfileLint {

  private final SelectKeys keys = new SelectKeys();
  private final ScopeLint scopes = new ScopeLint();
  private final IgnoreLint ignores = new IgnoreLint();

  private static final String BY_PREFIX = "by-prefix";
  private static final String FROM_FILE = "file(";

  public List<String> problems(JsonNode profile) {
    JsonNode namespaces = profile.path("namespaces");
    JsonNode files = profile.path("files");
    Run run =
        new Run(
            new LinkedHashSet<>(namespaces.propertyNames()),
            files.valueStream().map(file -> file.path("id").asString()).toList());
    namespaces.properties().stream()
        .filter(namespace -> namespace.getValue().has("prefixes-from"))
        .forEach(namespace -> run.prefixed.add(namespace.getKey()));
    IntStream.range(0, files.size())
        .forEach(i ->
            run.pattern(
                PatternPlace.HEADER, files.path(i).path("header"), "/files/" + i + "/header"));
    profile
        .path("scopes")
        .properties()
        .forEach(scope ->
            run.scope(scope.getValue(), "/scopes/" + Run.escaped(scope.getKey()) + "/from"));
    JsonNode nodes = profile.path("nodes");
    IntStream.range(0, nodes.size()).forEach(i -> run.node(nodes.path(i), "/nodes/" + i));
    JsonNode mentions = profile.path("mentions");
    IntStream.range(0, mentions.size())
        .forEach(i -> run.mention(mentions.path(i), "/mentions/" + i));
    JsonNode coded = profile.path("code-mentions");
    IntStream.range(0, coded.size())
        .forEach(i ->
            run.pattern(
                PatternPlace.MENTION,
                coded.path(i).path("pattern"),
                "/code-mentions/" + i + "/pattern",
                List.of("id")));
    List<String> problems = new ArrayList<>(run.unnamed());
    problems.addAll(scopes.problems(profile));
    problems.addAll(ignores.problems(profile));
    IntStream.range(0, nodes.size())
        .forEach(i -> problems.addAll(keys.problems(nodes.path(i), "/nodes/" + i)));
    return problems;
  }

  private static final class Run {

    private final Set<String> declared;
    private final List<String> fileIds;
    private final Set<String> named = new HashSet<>();
    private final Set<String> prefixed = new LinkedHashSet<>();
    private final List<String> problems = new ArrayList<>();

    Run(Set<String> declared, List<String> fileIds) {
      this.declared = declared;
      this.fileIds = List.copyOf(fileIds);
    }

    void scope(JsonNode scope, String where) {
      String from = scope.path("from").asString();
      if (from.startsWith(FROM_FILE) && from.endsWith(")")) {
        declaredIn(
            fileIds, "file id", from.substring(FROM_FILE.length(), from.length() - 1), where);
      }
    }

    void node(JsonNode node, String at) {
      kind(NodeKind::named, node.path("kind").asString(), at + "/kind");
      declaredIn(fileIds, "file id", node.path("in").asString(), at + "/in");
      pattern(PatternPlace.NODE, node.path("pattern"), at + "/pattern");
      pattern(PatternPlace.ID, node.path("id").path("pattern"), at + "/id/pattern");
      pattern(
          PatternPlace.NODE, node.path("id").path("heading-pattern"), at + "/id/heading-pattern");
      if (node.has("namespace")) {
        String namespace = node.path("namespace").asString();
        named.add(namespace);
        declaredIn(declared, "namespace", namespace, at + "/namespace");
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
          byPrefix ? List.of("prefix", "n") : List.of("id"));
      kind(EdgeKind::named, mention.path("edge").asString(), at + "/edge");
      if (byPrefix) {
        named.addAll(prefixed);
      } else {
        named.add(namespace);
        declaredIn(declared, "namespace", namespace, at + "/namespace");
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

    private void declaredIn(Collection<String> known, String what, String name, String where) {
      if (!known.contains(name)) {
        problems.add(
            where
                + ": "
                + what
                + " `"
                + name
                + "` is not declared; declared: "
                + String.join(", ", known));
      }
    }

    private static String escaped(String key) {
      return key.replace("~", "~0").replace("/", "~1");
    }
  }
}
