package dev.hodos.adapter.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.openapi.OpenApiLayer;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.adapter.sql.SqlLayer;
import dev.hodos.core.config.ConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LayersKeyTest {

  @TempDir private Path root;

  @Test
  void whenLayersNamesAnIdNoAdapterRegistersThenReadingFailsNamingTheKey() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "layers:\n  cobol: ['a/*.cbl']\n");

    assertThatThrownBy(() ->
            new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
                .read(root))
        .isInstanceOf(ConfigurationException.class)
        .hasMessageContaining(root.resolve("hodos.yml").toString())
        .hasMessageContaining("key `layers.cobol` is not a layer hodos knows")
        .hasMessageContaining("openapi");
  }

  @Test
  void whenLayerHasNoGlobsThenItsGlobsAreEmpty() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "layers:\n  openapi: ['api/*.yaml']\n");

    var layers =
        new ConfigurationReader(new Profiles(), List.of("links", "reachable", "size"))
            .read(root)
            .layers();

    assertThat(layers.globs(OpenApiLayer.ID)).containsExactly("api/*.yaml");
    assertThat(layers.globs(SqlLayer.ID)).isEmpty();
  }
}
