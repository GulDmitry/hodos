package dev.hodos.adapter.profile;

import dev.hodos.adapter.yaml.StrictYaml;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.profile.Column;
import dev.hodos.core.profile.FieldRule;
import dev.hodos.core.profile.FileSelector;
import dev.hodos.core.profile.IdRule;
import dev.hodos.core.profile.IgnoreRule;
import dev.hodos.core.profile.MentionRule;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.profile.ProfileException;
import dev.hodos.core.profile.Selection;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

public final class ProfileLoader {

  private final StrictYaml yaml = new StrictYaml();
  private final ProfileSchema schema = new ProfileSchema();
  private final ProfileLint lint = new ProfileLint();

  public Profile load(Path file) {
    JsonNode tree = read(file);
    refuse(schema.problems(tree), file);
    refuse(lint.problems(tree), file);
    return profile(tree, file.toString());
  }

  private JsonNode read(Path file) {
    String text;
    try {
      text = Files.readString(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
    try {
      return yaml.read(text);
    } catch (JacksonException e) {
      throw new ProfileException(file + ": " + e.getOriginalMessage(), e);
    }
  }

  private static void refuse(List<String> problems, Path file) {
    if (!problems.isEmpty()) {
      throw new ProfileException(
          problems.stream()
              .map(problem -> file + ": " + problem)
              .collect(Collectors.joining("\n")));
    }
  }

  private static Profile profile(JsonNode tree, String source) {
    return new Profile(
        tree.path("profile").asString(),
        tree.path("version").asInt(),
        tree.path("files").valueStream().map(ProfileLoader::file).toList(),
        tree.path("ignore")
            .valueStream()
            .map(ignore -> new IgnoreRule(text(ignore.path("glob")), text(ignore.path("block"))))
            .toList(),
        ScopeRules.scopes(tree.path("scopes")),
        ScopeRules.namespaces(tree.path("namespaces")),
        tree.path("nodes").valueStream().map(node -> node(node, source)).toList(),
        tree.path("mentions").valueStream().map(mention -> mention(mention, source)).toList());
  }

  private static FileSelector file(JsonNode file) {
    return new FileSelector(
        file.path("id").asString(), file.path("glob").asString(), text(file.path("header")));
  }

  private static NodeRule node(JsonNode node, String source) {
    return new NodeRule(
        NodeKind.named(node.path("kind").asString(), source),
        node.path("in").asString(),
        new Selection(
            node.path("select").asString(),
            node.path("levels").valueStream().map(JsonNode::asInt).toList(),
            text(node.path("under-heading"))),
        text(node.path("pattern")),
        new IdRule(
            columns(node.path("id").path("column")),
            text(node.path("id").path("pattern")),
            text(node.path("id").path("heading-pattern"))),
        text(node.path("namespace")),
        node.path("fields").properties().stream()
            .map(field -> field(field.getKey(), field.getValue(), source))
            .toList());
  }

  private static FieldRule field(String name, JsonNode field, String source) {
    JsonNode targets = field.path("targets");
    List<JsonNode> each = targets.isString() ? List.of(targets) : List.copyOf(targets.values());
    return new FieldRule(
        name,
        columns(field.path("column")),
        text(field.path("edge")).map(edge -> EdgeKind.named(edge, source)),
        each.stream().map(target -> NodeKind.named(target.asString(), source)).toList(),
        new TreeMap<>(
            field.path("attrs").properties().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, attr -> attr.getValue().asString()))));
  }

  private static MentionRule mention(JsonNode mention, String source) {
    return new MentionRule(
        mention.path("pattern").asString(),
        mention.path("namespace").asString(),
        EdgeKind.named(mention.path("edge").asString(), source),
        "expand".equals(mention.path("range").asString()));
  }

  private static List<Column> columns(JsonNode column) {
    List<JsonNode> each = column.isArray() ? List.copyOf(column.values()) : List.of(column);
    return each.stream()
        .filter(name -> !name.isMissingNode())
        .map(name ->
            name.isInt()
                ? (Column) new Column.Position(name.asInt())
                : new Column.Header(name.asString()))
        .toList();
  }

  private static Optional<String> text(JsonNode node) {
    return node.isString() ? Optional.of(node.stringValue()) : Optional.empty();
  }
}
