package dev.hodos.adapter.config;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import dev.hodos.core.config.ContractLayers;
import dev.hodos.core.config.CopyLayers;
import dev.hodos.core.config.Layers;
import dev.hodos.core.config.ModelLayers;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;

record LayersKey(@JsonUnwrapped ContractKeys contracts, @JsonUnwrapped ModelKeys models) {

  static Layers read(
      @Nullable CodeKey code,
      @Nullable LayersKey layers,
      @Nullable List<String> rules,
      @Nullable List<String> locales,
      @Nullable Map<String, String> concepts,
      Path file) {
    LayersKey read =
        Optional.ofNullable(layers)
            .orElseGet(() ->
                new LayersKey(
                    new ContractKeys(null, null, null, null, null),
                    new ModelKeys(null, null, null, null, null)));
    return new Layers(
        Optional.ofNullable(code).orElseGet(() -> new CodeKey(null, null, null)).read(file),
        new ContractLayers(
            globs("layers.openapi", read.contracts.openapi, file),
            globs("layers.migrations", read.contracts.migrations, file),
            globs("layers.entities", read.contracts.entities, file),
            globs("layers.asyncapi", read.contracts.asyncapi, file),
            globs("layers.proto", read.contracts.proto, file)),
        new ModelLayers(
            globs("layers.graphql", read.models.graphql, file),
            globs("layers.processes", read.models.processes, file),
            globs("layers.scip", read.models.scip, file)),
        new CopyLayers(
            globs("layers.catalogs", read.models.catalogs, file),
            globs("layers.routes", read.models.routes, file),
            Optional.ofNullable(locales).orElse(List.of()),
            concepts == null ? new TreeMap<>() : new TreeMap<>(concepts)),
        globs("rules", rules, file));
  }

  private static List<String> globs(String key, @Nullable List<String> globs, Path file) {
    return globs == null ? List.of() : CodeKey.globs(key, globs, file);
  }

  record ContractKeys(
      @Nullable List<String> openapi,
      @Nullable List<String> migrations,
      @Nullable List<String> entities,
      @Nullable List<String> asyncapi,
      @Nullable List<String> proto) {}

  record ModelKeys(
      @Nullable List<String> graphql,
      @Nullable List<String> processes,
      @Nullable List<String> scip,
      @Nullable List<String> catalogs,
      @Nullable List<String> routes) {}
}
