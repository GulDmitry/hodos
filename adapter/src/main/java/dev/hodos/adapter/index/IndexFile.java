package dev.hodos.adapter.index;

import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexStore;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

public final class IndexFile implements IndexStore {

  private final JsonMapper mapper = IndexJson.mapper();
  private final Path file;

  public IndexFile(Path root) {
    file = root.resolve(".hodos").resolve("index.json");
  }

  @Override
  public Optional<Index> read() {
    if (!Files.isRegularFile(file)) {
      return Optional.empty();
    }
    try {
      return Optional.of(mapper.readValue(Files.readString(file), Index.class));
    } catch (JacksonException _) {
      return Optional.empty();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  @Override
  public void write(Index index) {
    try {
      Files.createDirectories(file.getParent());
      Files.writeString(file, mapper.writeValueAsString(index) + "\n");
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
  }
}
