package dev.hodos.core.nav;

import java.util.Set;

/**
 * One written requirement or use case, labelled by hand: its id is {@code <section>#<item>}, or a
 * section alone, and its facts are the canonical ids of the generated facts that state it.
 */
public record OrgRow(String id, RowClass rowClass, Set<String> facts) {

  public OrgRow {
    facts = Set.copyOf(facts);
  }

  public String section() {
    int hash = id.indexOf('#');
    return hash < 0 ? id : id.substring(0, hash);
  }
}
