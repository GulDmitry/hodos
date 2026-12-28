package dev.hodos.core.layer;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.LayerSource;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

record FakeLayerSource(Set<NodeKind> kinds, Graph facts, Map<String, CanonicalId> words)
    implements LayerSource {

  FakeLayerSource {
    kinds = Set.copyOf(kinds);
    words = Map.copyOf(words);
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    return Optional.ofNullable(words.get(word));
  }
}
