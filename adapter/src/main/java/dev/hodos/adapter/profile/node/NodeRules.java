package dev.hodos.adapter.profile.node;

import dev.hodos.adapter.profile.coverage.RuleCoverage;
import dev.hodos.adapter.profile.load.Scopes;
import dev.hodos.adapter.profile.role.FileRole;
import dev.hodos.adapter.profile.select.FencedSelect;
import dev.hodos.adapter.profile.select.FieldTableSelect;
import dev.hodos.adapter.profile.select.FrontMatterSelect;
import dev.hodos.adapter.profile.select.HeadingSelect;
import dev.hodos.adapter.profile.select.ListItemSelect;
import dev.hodos.adapter.profile.select.Placed;
import dev.hodos.adapter.profile.select.RowSelect;
import dev.hodos.adapter.profile.select.Select;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Declaration;
import dev.hodos.core.graph.Node;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.profile.ProfileException;
import dev.hodos.core.tree.DocumentTree;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class NodeRules {

  private final List<NodeRule> rules;
  private final boolean fencedIgnored;
  private final Scopes scopes;
  private final Unmatched unmatched;
  private final RuleCoverage coverage;

  public NodeRules(Profile profile) {
    rules = profile.nodes();
    scopes = new Scopes(profile);
    unmatched = new Unmatched(profile);
    coverage = new RuleCoverage(profile);
    fencedIgnored =
        profile.ignores().stream()
            .anyMatch(ignore -> ignore.block().filter("fenced"::equals).isPresent());
  }

  public Ruled ruled(DocumentTree tree, FileRole role) {
    List<Built> built = built(tree, role);
    return new Ruled(
        built,
        unmatched.diagnostics(tree, role.id(), built),
        built.stream().map(each -> coverage.node(each.rule())).collect(Collectors.toSet()));
  }

  List<Node> nodes(DocumentTree tree, FileRole role) {
    return built(tree, role).stream().map(Built::node).toList();
  }

  public List<Declaration> declarations(
      DocumentTree tree, FileRole role, List<Built> built, List<Node> nodes) {
    return nodes.stream()
        .flatMap(node ->
            built.stream()
                .filter(each -> each.node().span().equals(node.span()))
                .filter(each -> each.node().kind() == node.kind())
                .limit(1)
                .flatMap(each -> each.rule().namespace().stream())
                .flatMap(namespace ->
                    named(node, namespace, scopes.reach(namespace, tree.file(), role.id()))))
        .toList();
  }

  private static Stream<Declaration> named(Node node, String namespace, String reach) {
    return Stream.concat(
        Stream.of(new Declaration(node, namespace, reach)),
        Arrays.stream(node.fields().getOrDefault("aliases", "").split(","))
            .map(String::strip)
            .filter(alias -> !alias.isEmpty())
            .distinct()
            .map(alias -> new Declaration(node, namespace, reach, Optional.of(alias))));
  }

  List<Built> built(DocumentTree tree, FileRole role) {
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
        })
        .toList();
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
}
