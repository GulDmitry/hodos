package dev.hodos.core.finding;

import java.util.Comparator;

/** A reviewed link: its two ends, its kind, and the fingerprint its specification end had then. */
public record Stamp(String from, String kind, String to, String fingerprint)
    implements Comparable<Stamp> {

  private static final Comparator<Stamp> ORDER =
      Comparator.comparing(Stamp::from)
          .thenComparing(Stamp::kind)
          .thenComparing(Stamp::to)
          .thenComparing(Stamp::fingerprint);

  public boolean sameLink(Stamp other) {
    return from.equals(other.from) && kind.equals(other.kind) && to.equals(other.to);
  }

  public String link() {
    return "`" + from + "` " + kind + " `" + to + "`";
  }

  @Override
  public int compareTo(Stamp other) {
    return ORDER.compare(this, other);
  }
}
