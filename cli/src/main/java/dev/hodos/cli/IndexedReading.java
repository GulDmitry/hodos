package dev.hodos.cli;

import dev.hodos.adapter.http.JdkHttp;
import dev.hodos.adapter.index.VectorsFile;
import dev.hodos.adapter.model.ModelDrivers;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.index.Dense;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.Reading;
import dev.hodos.core.port.Embedder;
import dev.hodos.core.port.SpecTree;
import java.nio.file.Path;
import java.time.InstantSource;
import java.util.Optional;
import java.util.function.Supplier;

final class IndexedReading {

  private IndexedReading() {}

  static Reading of(
      Path state,
      Configuration configuration,
      Supplier<Index> whole,
      SpecTree tree,
      InstantSource clock) {
    VectorsFile vectors = new VectorsFile(state);
    Optional<Embedder> embedder =
        new ModelDrivers(System.getenv(), new JdkHttp(), clock).embedder(configuration.nav());
    return new Reading(
        tree,
        () ->
            embedder
                .map(each -> DenseVectors.of(vectors, configuration, whole.get(), tree, each))
                .orElseGet(Dense::off));
  }
}
