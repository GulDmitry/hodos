package dev.hodos.cli;

import dev.hodos.adapter.filesystem.MountedTree;
import dev.hodos.adapter.treesitter.AngularFacts;
import dev.hodos.adapter.treesitter.CallFacts;
import dev.hodos.adapter.treesitter.DoctrineFacts;
import dev.hodos.adapter.treesitter.JpaFacts;
import dev.hodos.adapter.treesitter.PhpRoutes;
import dev.hodos.adapter.treesitter.QueryLayer;
import dev.hodos.adapter.treesitter.SharedReads;
import dev.hodos.adapter.treesitter.SpringFacts;
import dev.hodos.adapter.treesitter.TreeSitterQueries;
import dev.hodos.core.port.LayerSource;
import java.util.List;
import java.util.SortedMap;

final class CodeFactLayers {

  private CodeFactLayers() {}

  static List<String> extensions() {
    return List.of(".java", ".php", ".ts");
  }

  static List<LayerSource> of(MountedTree mounted) {
    SortedMap<String, String> texts = mounted.texts(extensions());
    try (SharedReads queries = new SharedReads(new TreeSitterQueries())) {
      return List.of(
          new SpringFacts(queries, texts),
          new JpaFacts(queries, texts),
          new DoctrineFacts(queries, texts),
          new PhpRoutes(queries, texts),
          new AngularFacts(queries, texts),
          new CallFacts(queries, texts),
          new QueryLayer(queries, texts, List.of("spring/components")));
    }
  }
}
