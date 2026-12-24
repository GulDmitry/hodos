package dev.hodos.core.index;

import dev.hodos.core.cache.Sha256;

public record GeneratedSummary(String id, String hash, String text) {

  public static GeneratedSummary of(String id, String source, String text) {
    return new GeneratedSummary(id, Sha256.of(source), text);
  }

  boolean freshFor(String source) {
    return hash.equals(Sha256.of(source));
  }
}
