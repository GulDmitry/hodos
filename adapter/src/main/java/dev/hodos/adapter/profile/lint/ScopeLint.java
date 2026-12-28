package dev.hodos.adapter.profile.lint;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import tools.jackson.databind.JsonNode;

final class ScopeLint {

  private static final String FILE_OF = "file(";

  List<String> problems(JsonNode profile) {
    JsonNode scopes = profile.path("scopes");
    Run run =
        new Run(
            scopes.properties().stream()
                .collect(
                    Collectors.toMap(
                        Map.Entry::getKey, scope -> scope.getValue().path("parent").asString())),
            new LinkedHashSet<>(scopes.propertyNames()),
            profile
                .path("files")
                .valueStream()
                .map(file -> file.path("id").asString())
                .collect(Collectors.toCollection(LinkedHashSet::new)));
    scopes.properties().forEach(scope -> run.scope(scope.getKey(), scope.getValue()));
    profile
        .path("namespaces")
        .properties()
        .forEach(namespace -> run.namespace(namespace.getKey(), namespace.getValue()));
    return run.problems;
  }

  private static final class Run {

    private final Map<String, String> parents;
    private final Set<String> scopes;
    private final Set<String> fileIds;
    private final List<String> problems = new ArrayList<>();

    Run(Map<String, String> parents, Set<String> scopes, Set<String> fileIds) {
      this.parents = Map.copyOf(parents);
      this.scopes = Set.copyOf(scopes);
      this.fileIds = Set.copyOf(fileIds);
    }

    void scope(String name, JsonNode rule) {
      String at = "/scopes/" + name;
      if (rule.has("parent")) {
        named(scopes, "scope", rule.path("parent").asString(), at + "/parent");
      }
      String from = rule.path("from").asString();
      if (rule.has("from") && !from(from)) {
        problems.add(at + "/from: `" + from + "` is none of directory, file, file(<file id>)");
      }
      if (rule.has("parent") && !rule.has("from")) {
        problems.add(at + "/from: scope `" + name + "` has a parent and no from");
      }
      List<String> ancestry = ancestry(name);
      if (ancestry.contains(parents.get(ancestry.getLast()))) {
        problems.add(at + "/parent: scope `" + name + "` is its own ancestor");
      }
      source(rule.path("alias-from"), at + "/alias-from");
    }

    void namespace(String name, JsonNode rule) {
      String at = "/namespaces/" + name;
      String declaredIn = rule.path("declared-in").asString();
      String reach = rule.path("reach").asString();
      named(scopes, "scope", declaredIn, at + "/declared-in");
      named(scopes, "scope", reach, at + "/reach");
      if (scopes.contains(reach) && !ancestry(declaredIn).contains(reach)) {
        problems.add(at + "/reach: scope `" + reach + "` holds no scope `" + declaredIn + "`");
      }
      source(rule.path("prefixes-from"), at + "/prefixes-from");
    }

    private static boolean from(String from) {
      return "directory".equals(from)
          || "file".equals(from)
          || (from.startsWith(FILE_OF) && from.endsWith(")"));
    }

    private void source(JsonNode source, String at) {
      if (source.isObject()) {
        named(fileIds, "file id", source.path("file").asString(), at + "/file");
      }
    }

    private void named(Set<String> known, String what, String name, String at) {
      if (!known.contains(name)) {
        problems.add(
            at
                + ": "
                + what
                + " `"
                + name
                + "` is not declared; declared: "
                + known.stream().sorted().collect(Collectors.joining(", ")));
      }
    }

    private List<String> ancestry(String scope) {
      List<String> ancestry = new ArrayList<>();
      String next = scope;
      while (next != null && !ancestry.contains(next)) {
        ancestry.add(next);
        next = parents.get(next);
      }
      return ancestry;
    }
  }
}
