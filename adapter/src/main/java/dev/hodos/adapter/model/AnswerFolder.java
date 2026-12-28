package dev.hodos.adapter.model;

import dev.hodos.core.digest.Sha256;
import dev.hodos.core.port.Answers;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.Turn;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class AnswerFolder implements Answers {

  private final Path folder;
  private final JsonMapper mapper =
      JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();

  public AnswerFolder(Path folder) {
    this.folder = folder;
  }

  @Override
  public Optional<Turn> read(String key) {
    try {
      Kept entry = mapper.readValue(Files.readString(file(key)), Kept.class);
      return entry.key().equals(key) ? Optional.of(entry.turn()) : Optional.empty();
    } catch (IOException | JacksonException _) {
      return Optional.empty();
    }
  }

  @Override
  public void write(String key, Turn turn) {
    try {
      Files.createDirectories(folder);
      if (!Files.exists(folder.resolve(".gitignore"))) {
        Files.writeString(folder.resolve(".gitignore"), "*\n");
      }
      Path temporary = Files.createTempFile(folder, ".", ".tmp");
      Files.writeString(temporary, mapper.writeValueAsString(Kept.of(key, turn)) + "\n");
      replace(temporary, file(key));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write the answer under " + folder, e);
    }
  }

  private Path file(String key) {
    return folder.resolve(Sha256.of(key) + ".json");
  }

  private static void replace(Path temporary, Path target) throws IOException {
    try {
      Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE);
    } catch (AtomicMoveNotSupportedException _) {
      Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
    }
  }

  private record Kept(
      String key,
      String text,
      List<ToolCall> calls,
      int inputTokens,
      int outputTokens,
      int cacheWritten,
      int cacheRead) {

    static Kept of(String key, Turn turn) {
      return new Kept(
          key,
          turn.text(),
          turn.calls(),
          turn.inputTokens(),
          turn.outputTokens(),
          turn.cacheWritten(),
          turn.cacheRead());
    }

    Turn turn() {
      return new Turn(text, calls, inputTokens, outputTokens, cacheWritten, cacheRead);
    }
  }
}
