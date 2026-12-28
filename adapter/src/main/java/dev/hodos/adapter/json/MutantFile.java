package dev.hodos.adapter.json;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.finding.Mutant;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class MutantFile {

  private final JsonMapper mapper =
      JsonMapper.builder()
          .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
          .enable(DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES)
          .enable(SerializationFeature.INDENT_OUTPUT)
          .build();
  private final Path file;

  public MutantFile(Path file) {
    this.file = file;
  }

  public List<Mutant> read() {
    if (!Files.exists(file)) {
      return List.of();
    }
    try {
      return List.copyOf(
          mapper.readValue(StoredText.read(file), new TypeReference<List<Mutant>>() {}));
    } catch (JacksonException e) {
      throw new ConfigurationException(file + ": " + e.getOriginalMessage(), e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  public void write(List<Mutant> mutants) {
    try {
      Files.createDirectories(Objects.requireNonNull(file.toAbsolutePath().getParent()));
      Files.writeString(
          file,
          mapper.writeValueAsString(
                  mutants.stream().sorted(Comparator.comparing(Mutant::scenario)).toList())
              + "\n");
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
  }
}
