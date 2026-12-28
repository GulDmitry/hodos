package dev.hodos.adapter.nav;

import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Transcript;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class TranscriptFile {

  private final JsonMapper mapper =
      JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();

  public void write(Path file, Transcript transcript) {
    try {
      Files.createDirectories(file.toAbsolutePath().getParent());
      Files.writeString(file, mapper.writeValueAsString(transcript) + "\n");
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write the transcript " + file, e);
    }
  }

  public void clear(Path directory) {
    stored(directory)
        .forEach(file -> {
          try {
            Files.delete(file);
          } catch (IOException e) {
            throw new UncheckedIOException("Cannot clear the transcript " + file, e);
          }
        });
  }

  public SortedMap<Path, Transcript> read(Path directory) {
    SortedMap<Path, Transcript> read = new TreeMap<>();
    stored(directory).forEach(file -> read.put(file, one(file)));
    return read;
  }

  private static List<Path> stored(Path directory) {
    if (!Files.isDirectory(directory)) {
      return List.of();
    }
    try (Stream<Path> files = Files.walk(directory)) {
      return files.filter(file -> file.getFileName().toString().endsWith(".json")).toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the transcripts under " + directory, e);
    }
  }

  private Transcript one(Path file) {
    try {
      return mapper.readValue(Files.readString(file), Transcript.class);
    } catch (IOException | JacksonException e) {
      throw new CaseException(file + " holds no transcript: " + e.getMessage(), e);
    }
  }
}
