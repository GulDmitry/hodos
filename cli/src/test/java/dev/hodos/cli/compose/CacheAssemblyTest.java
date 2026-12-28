package dev.hodos.cli.compose;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CacheAssemblyTest {

  @TempDir private Path root;
  @TempDir private Path state;

  @Test
  void aCacheEntryLandsInTheStateFolderAndNotInTheTree() {
    CacheAssembly cache =
        CacheAssembly.of(
            root, new Locations(Optional.empty(), Optional.of(state)), new CacheOptions());

    cache.cache().write("key", "payload");

    assertThat(state.resolve("cache")).isDirectory();
    assertThat(root.resolve(".hodos")).doesNotExist();
  }
}
