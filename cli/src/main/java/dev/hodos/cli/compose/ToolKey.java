package dev.hodos.cli.compose;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public final class ToolKey {

  static final String DEVELOPMENT = "development";
  private static final String RESOURCE = "tool-key";

  public String value() {
    try (InputStream digest = ToolKey.class.getResourceAsStream(RESOURCE)) {
      if (digest == null) {
        return DEVELOPMENT;
      }
      return new String(digest.readAllBytes(), StandardCharsets.UTF_8).strip()
          + "-"
          + Runtime.version().feature();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the resource " + RESOURCE, e);
    }
  }
}
