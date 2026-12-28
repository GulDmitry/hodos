package dev.hodos.core.change;

import dev.hodos.core.graph.CanonicalId;
import java.util.Locale;
import java.util.Optional;

/**
 * One node added, removed, changed or renamed between two revisions; a rename keeps its earlier id.
 */
public record Change(Kind kind, CanonicalId id, Optional<CanonicalId> before) {

  /** How a node differs between the two revisions. */
  public enum Kind {
    ADDED,
    REMOVED,
    CHANGED,
    RENAMED;

    public String label() {
      return name().toLowerCase(Locale.ROOT);
    }
  }

  public Change(Kind kind, CanonicalId id) {
    this(kind, id, Optional.empty());
  }
}
