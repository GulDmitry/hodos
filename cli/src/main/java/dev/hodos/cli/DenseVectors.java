package dev.hodos.cli;

import dev.hodos.adapter.index.VectorsFile;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.index.Dense;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.Open;
import dev.hodos.core.index.Vectors;
import dev.hodos.core.port.Embedder;
import dev.hodos.core.port.SpecTree;

final class DenseVectors {

  private DenseVectors() {}

  static Dense of(
      VectorsFile file,
      Configuration configuration,
      Index index,
      SpecTree tree,
      Embedder embedder) {
    Vectors stored = file.read();
    Vectors now =
        stored.refreshed(
            configuration.nav().embedding().orElseThrow().name(),
            new Open(tree).texts(index),
            embedder);
    if (!now.equals(stored)) {
      file.write(now);
    }
    return new Dense(now, embedder, configuration.caps().denseNodes());
  }
}
