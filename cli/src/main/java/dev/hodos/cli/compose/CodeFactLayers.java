package dev.hodos.cli.compose;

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
import dev.hodos.core.layer.MountedLayer;
import dev.hodos.core.org.Mount;
import dev.hodos.core.port.LayerSource;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedMap;
import java.util.stream.Stream;

public final class CodeFactLayers {

  private CodeFactLayers() {}

  public static List<String> extensions() {
    return List.of(".java", ".php", ".ts");
  }

  public static List<LayerSource> of(MountedTree mounted) {
    SortedMap<String, String> all = mounted.texts(extensions());
    List<LayerSource> layers = new ArrayList<>();
    try (SharedReads queries = new SharedReads(new TreeSitterQueries())) {
      for (Mount mount : mounted.mounted()) {
        SortedMap<String, String> texts = all.subMap(mount.id() + "/", mount.id() + "0");
        Stream.<LayerSource>of(
                new SpringFacts(queries, texts),
                new JpaFacts(queries, texts),
                new DoctrineFacts(queries, texts),
                new PhpRoutes(queries, texts),
                new AngularFacts(queries, texts),
                new CallFacts(queries, texts),
                new QueryLayer(queries, texts, List.of("spring/components")))
            .map(layer -> new MountedLayer(mount.id(), layer))
            .forEach(layers::add);
      }
    }
    return layers;
  }
}
