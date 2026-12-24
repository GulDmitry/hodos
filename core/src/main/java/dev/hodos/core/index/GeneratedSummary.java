package dev.hodos.core.index;

public record GeneratedSummary(String id, String hash, String text) {

  public static GeneratedSummary of(String id, String source, String text) {
    return new GeneratedSummary(id, IndexMeta.sha256(source), text);
  }

  boolean freshFor(String source) {
    return hash.equals(IndexMeta.sha256(source));
  }
}
