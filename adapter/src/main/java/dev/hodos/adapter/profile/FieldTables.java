package dev.hodos.adapter.profile;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Resolution;
import dev.hodos.core.graph.Resolver;
import dev.hodos.core.profile.FieldRule;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Row;
import dev.hodos.core.tree.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class FieldTables {

  private static final int PAIR = 2;

  private final List<NodeRule> rules;
  private final MentionScan mentions;

  FieldTables(Profile profile) {
    rules =
        profile.nodes().stream()
            .filter(rule -> "field-table".equals(rule.select().kind()))
            .toList();
    mentions = new MentionScan(profile);
  }

  Fragment edges(
      DocumentTree tree, FileRole role, List<Node> nodes, Resolver resolver, MentionPlace place) {
    List<Edge> edges = new ArrayList<>();
    List<Diagnostic> diagnostics = new ArrayList<>();
    for (Table table : tables(tree)) {
      Optional<Owner> owner = owner(table, role, nodes);
      if (owner.isPresent()) {
        for (Row row : table.rows()) {
          field(owner.get().rule(), row)
              .ifPresent(field ->
                  mentions
                      .references(row.cells().get(1).inlines(), owner.get().node().id(), place)
                      .forEach(reference ->
                          add(
                              field,
                              resolver.resolve(reference.as(field.edge().orElseThrow())),
                              edges,
                              diagnostics)));
        }
      }
    }
    return new Fragment(List.of(), edges, diagnostics);
  }

  private static void add(
      FieldRule field, Resolution resolution, List<Edge> edges, List<Diagnostic> diagnostics) {
    Optional<Diagnostic> outside = outside(field, resolution);
    if (outside.isPresent()) {
      diagnostics.add(outside.get());
    } else {
      edges.add(resolution.edge(field.attributes()));
      resolution.diagnostic().ifPresent(diagnostics::add);
    }
  }

  private static List<Table> tables(DocumentTree tree) {
    return tree.blocks().stream().filter(Table.class::isInstance).map(Table.class::cast).toList();
  }

  private Optional<Owner> owner(Table table, FileRole role, List<Node> nodes) {
    return nodes.stream()
        .filter(node -> node.span().lastLine() == table.span().lastLine())
        .flatMap(node ->
            rules.stream()
                .filter(rule -> rule.in().equals(role.id()) && rule.kind() == node.kind())
                .map(rule -> new Owner(rule, node)))
        .findFirst();
  }

  private static Optional<FieldRule> field(NodeRule rule, Row row) {
    if (row.cells().size() < PAIR) {
      return Optional.empty();
    }
    String name = Plain.text(row.cells().getFirst().inlines());
    return rule.fields().stream()
        .filter(field -> field.field().equals(name) && field.edge().isPresent())
        .findFirst();
  }

  private static Optional<Diagnostic> outside(FieldRule field, Resolution resolution) {
    return Optional.of(resolution)
        .filter(Resolution::resolved)
        .map(resolved -> resolved.bound().getFirst().node())
        .filter(target -> !field.targets().isEmpty() && !field.targets().contains(target.kind()))
        .map(_ ->
            new Diagnostic(
                "field-target",
                field.field() + " names " + resolution.reference().name() + " outside its targets",
                List.of(resolution.reference().span())));
  }

  private record Owner(NodeRule rule, Node node) {}
}
