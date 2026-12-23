package dev.hodos.core.graph;

import java.util.Locale;

public record CanonicalId(String value) implements Comparable<CanonicalId> {

  public static CanonicalId declared(String scope, String id) {
    return new CanonicalId(scope + "#" + id);
  }

  public static CanonicalId slugged(String scope, String title) {
    String slug = title.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
    return declared(scope, slug.replaceAll("^-|-$", ""));
  }

  @Override
  public int compareTo(CanonicalId other) {
    return value.compareTo(other.value);
  }
}
