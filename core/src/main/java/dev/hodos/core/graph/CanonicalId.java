package dev.hodos.core.graph;

import java.util.Locale;
import java.util.Optional;

public record CanonicalId(String value) implements Comparable<CanonicalId> {

  public static CanonicalId declared(String scope, String id) {
    return new CanonicalId(scope + "#" + id);
  }

  public static CanonicalId namespaced(String scope, String namespace, String id) {
    return declared(scope, namespace + ":" + id);
  }

  public static CanonicalId slugged(String scope, String title) {
    String slug = title.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
    return declared(scope, slug.replaceAll("^-|-$", ""));
  }

  public String scope() {
    int hash = value.indexOf('#');
    return hash < 0 ? value : value.substring(0, hash);
  }

  public Optional<String> local() {
    int hash = value.indexOf('#');
    return hash < 0 ? Optional.empty() : Optional.of(value.substring(hash + 1));
  }

  @Override
  public int compareTo(CanonicalId other) {
    return value.compareTo(other.value);
  }
}
