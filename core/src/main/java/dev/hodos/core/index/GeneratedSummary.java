package dev.hodos.core.index;

import dev.hodos.core.digest.Sha256;
import java.util.List;

public record GeneratedSummary(
    String id, String hash, String text, List<String> queries, String model) {

  public GeneratedSummary {
    queries = List.copyOf(queries);
  }

  public static GeneratedSummary of(String id, String source, String text) {
    return of(id, source, text, List.of(), "");
  }

  public static GeneratedSummary of(
      String id, String source, String text, List<String> queries, String model) {
    return new GeneratedSummary(id, Sha256.of(source), text, queries, model);
  }

  boolean freshFor(String source) {
    return hash.equals(Sha256.of(source));
  }

  String searched() {
    return String.join(" ", text, String.join(" ", queries)).strip();
  }
}
