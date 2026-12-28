package dev.hodos.adapter.profile.mention;

import dev.hodos.adapter.profile.coverage.RuleCoverage;
import dev.hodos.adapter.profile.node.Built;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Resolution;
import dev.hodos.core.graph.Resolver;
import dev.hodos.core.profile.FieldRule;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.tree.DocumentTree;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

final class FieldTables {

  private final FieldRows rows = new FieldRows();
  private final MentionScan mentions;
  private final RuleCoverage coverage;

  FieldTables(Profile profile) {
    mentions = new MentionScan(profile);
    coverage = new RuleCoverage(profile);
  }

  Fielded edges(
      DocumentTree tree,
      List<Built> built,
      List<Node> nodes,
      Resolver resolver,
      MentionPlace place) {
    List<FieldRow> read = rows.rows(tree, built, nodes).toList();
    List<Edge> edges = new ArrayList<>();
    List<Diagnostic> diagnostics = new ArrayList<>();
    Set<String> fired = new HashSet<>();
    read.forEach(row ->
        mentions
            .references(row.row().cells().get(1).inlines(), row.owner().node().id(), place)
            .forEach(reference ->
                add(
                    row,
                    resolver.resolve(reference.as(row.field().edge().orElseThrow())),
                    edges,
                    diagnostics,
                    fired)));
    return new Fielded(
        new Fragment(List.of(), edges, diagnostics),
        read.stream().map(row -> row.row().span().firstLine()).toList(),
        fired);
  }

  private void add(
      FieldRow row,
      Resolution resolution,
      List<Edge> edges,
      List<Diagnostic> diagnostics,
      Set<String> fired) {
    Optional<Diagnostic> outside = outside(row.field(), resolution);
    if (outside.isPresent()) {
      diagnostics.add(outside.get());
    } else {
      edges.add(resolution.edge(row.field().attributes()));
      resolution.diagnostic().ifPresent(diagnostics::add);
      fired.add(coverage.field(row.owner().rule(), row.field()));
    }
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
}
