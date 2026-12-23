package dev.hodos.adapter.profile;

import dev.hodos.core.graph.Node;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.profile.ProfileException;
import dev.hodos.core.tree.DocumentTree;
import java.util.List;
import java.util.stream.Stream;

final class NodeRules {

  private final List<NodeRule> rules;
  private final boolean fencedIgnored;

  NodeRules(Profile profile) {
    rules = profile.nodes();
    fencedIgnored =
        profile.ignores().stream()
            .anyMatch(ignore -> ignore.block().filter("fenced"::equals).isPresent());
  }

  List<Node> nodes(DocumentTree tree, FileRole role) {
    List<Placed> placed = Placed.of(tree);
    return rules.stream()
        .filter(rule -> rule.in().equals(role.id()))
        .flatMap(rule -> select(rule.select().kind()).nodes(rule, placed))
        .toList();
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
