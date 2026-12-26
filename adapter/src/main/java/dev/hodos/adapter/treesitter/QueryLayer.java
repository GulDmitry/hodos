package dev.hodos.adapter.treesitter;

import dev.hodos.adapter.treesitter.QueryRun.Hit;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.port.LayerSource;
import dev.hodos.core.port.SourceQueries;
import dev.hodos.core.port.SourceQueries.Capture;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class QueryLayer implements LayerSource {

  private final Set<NodeKind> kinds;
  private final Graph facts;

  public QueryLayer(
      SourceQueries queries, SortedMap<String, String> sources, List<String> queryNames) {
    try (QueryRun run = new QueryRun(queries, sources)) {
      List<Node> nodes = new ArrayList<>();
      Map<String, Qualifier> qualifiers = new HashMap<>();
      List<QueryFile> files =
          queryNames.stream()
              .map(name -> QueryFile.parse(name, TreeSitterQueries.source(name)))
              .toList();
      for (QueryFile file : files) {
        for (Hit hit : run.hits(file.language(), file.name())) {
          Qualifier qualifier =
              qualifiers.computeIfAbsent(file.language(), each -> Qualifier.of(run, each));
          node(file, hit, qualifier).ifPresent(nodes::add);
        }
      }
      kinds =
          sources.isEmpty()
              ? Set.of()
              : files.stream().map(QueryFile::kind).collect(Collectors.toSet());
      facts = new Graph(nodes, List.of(), run.diagnostics());
    }
  }

  @Override
  public Set<NodeKind> kinds() {
    return kinds;
  }

  @Override
  public Graph facts() {
    return facts;
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    return Optional.empty();
  }

  private static Optional<Node> node(QueryFile file, Hit hit, Qualifier qualifier) {
    return hit.match()
        .first(file.id())
        .map(id -> {
          SortedMap<String, String> fields = new TreeMap<>();
          file.fields()
              .forEach((field, capture) ->
                  hit.match()
                      .first(capture)
                      .map(Capture::text)
                      .ifPresent(text -> fields.put(field, text)));
          String stack = file.name().substring(0, file.name().indexOf('/'));
          String simple = Literals.text(id.text(), Map.of()).orElse(id.text());
          String named = qualifier.of(hit.file(), simple);
          if (!named.equals(simple)) {
            fields.put(FieldFact.DISPLAY, stack + ":" + simple);
          }
          return new Node(
              CanonicalId.namespaced("", file.kind().label(), stack + ":" + named),
              file.kind(),
              stack,
              id.span(),
              fields);
        });
  }
}
