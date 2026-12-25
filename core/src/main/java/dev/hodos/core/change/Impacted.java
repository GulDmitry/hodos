package dev.hodos.core.change;

import dev.hodos.core.graph.CanonicalId;
import java.util.Comparator;

/** A node a change reaches, and why. */
public record Impacted(CanonicalId id, String reason) implements Comparable<Impacted> {

  private static final Comparator<Impacted> ORDER =
      Comparator.comparing(Impacted::id).thenComparing(Impacted::reason);

  @Override
  public int compareTo(Impacted other) {
    return ORDER.compare(this, other);
  }
}
