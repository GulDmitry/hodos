package dev.hodos.adapter.profile;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Declaration;
import dev.hodos.core.graph.Node;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.profile.ProfileException;
import dev.hodos.core.tree.DocumentTree;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

final class NodeRules {

  private final List<NodeRule> rules;
  private final boolean fencedIgnored;
  private final Scopes scopes;

  NodeRules(Profile profile) {
    rules = profile.nodes();
    scopes = new Scopes(profile);
    fencedIgnored =
        profile.ignores().stream()
            .anyMatch(ignore -> ignore.block().filter("fenced"::equals).isPresent());
  }

  List<Node> nodes(DocumentTree tree, FileRole role) {
    return built(tree, role).map(Built::node).toList();
  }

  List<Declaration> declarations(DocumentTree tree, FileRole role) {
    return built(tree, role)
        .flatMap(built ->
            built.rule().namespace().stream()
                .map(namespace ->
                    new Declaration(
                        built.node(), namespace, scopes.reach(namespace, tree.file(), role.id()))))
        .toList();
  }

  private Stream<Built> built(DocumentTree tree, FileRole role) {
    List<Placed> placed = Placed.of(tree);
    return rules.stream()
        .filter(rule -> rule.in().equals(role.id()))
        .flatMap(rule -> {
          String scope =
              rule.namespace()
                  .map(namespace -> scopes.declaredIn(namespace, tree.file(), role.id()))
                  .orElse(tree.file());
          return select(rule.select().kind())
              .nodes(rule, placed)
              .map(node -> new Built(rule, scoped(node, rule.namespace(), scope)));
        });
  }

  private static Node scoped(Node node, Optional<String> namespace, String scope) {
    String local = node.id().local().orElse("");
    return new Node(
        namespace
            .map(declared -> CanonicalId.namespaced(scope, declared, local))
            .orElseGet(() -> CanonicalId.declared(scope, local)),
        node.kind(),
        node.layer(),
        node.span(),
        node.fields());
  }

  private Select select(String kind) {
    return switch (kind) {
      case "heading" -> new HeadingSelect();
      case "table-row" -> new RowSelect();
      case "field-table" -> new FieldTableSelect();
      case "front-matter" -> new FrontMatterSelect();
      case "list-item" -> new ListItemSelect();
      case "fenced-block" -> fencedIgnored ? (_, _) -> Stream.empty() : new FencedSelect();
      case null, default ->
          throw new ProfileException("select `" + kind + "` is not one hodos has");
    };
  }

  private record Built(NodeRule rule, Node node) {}
}
