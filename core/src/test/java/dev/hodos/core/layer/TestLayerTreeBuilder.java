package dev.hodos.core.layer;

import dev.hodos.core.graph.Graph;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class TestLayerTreeBuilder {

  LayerTree over(FakeLayerSource... sources) {
    return new LayerTree(
        new FakeSpecTree(new Graph(List.of(), List.of(), List.of()), Set.of(), Map.of(), Map.of()),
        List.of(sources));
  }
}
