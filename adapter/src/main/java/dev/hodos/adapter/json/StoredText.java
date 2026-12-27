package dev.hodos.adapter.json;

import dev.hodos.core.config.ConfigurationException;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Files;
import java.nio.file.Path;

final class StoredText {

  private StoredText() {}

  static String read(Path file) throws IOException {
    try {
      return Files.readString(file);
    } catch (CharacterCodingException e) {
      throw new ConfigurationException(file + ": the file is not UTF-8 text", e);
    }
  }
}
