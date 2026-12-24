package dev.hodos.adapter.index;

import dev.hodos.core.index.Vectors;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

public final class VectorsFile {

  private final JsonMapper mapper = IndexJson.mapper();
  private final Path file;

  public VectorsFile(Path root) {
    file = root.resolve(".hodos").resolve("vectors.json");
  }

  public Vectors read() {
    if (!Files.isRegularFile(file)) {
      return Vectors.none();
    }
    try {
      return mapper.readValue(Files.readString(file), Vectors.class);
    } catch (JacksonException _) {
      return Vectors.none();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  public void write(Vectors vectors) {
    try {
      Files.createDirectories(file.getParent());
      Files.writeString(file, mapper.writeValueAsString(vectors) + "\n");
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
  }
}
