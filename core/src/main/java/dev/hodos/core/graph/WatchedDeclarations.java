package dev.hodos.core.graph;

import dev.hodos.core.digest.Sha256;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * A lookup that notes what it was asked and a digest of each answer. A page compiled through it
 * stays valid while {@link #holds} says every answer is the same.
 */
public final class WatchedDeclarations implements Declarations {

  private static final String NAMED = "named";
  private static final String SCOPE = "scope";
  private static final String ALIASED = "aliased";
  private static final String DECLARES = "declares";

  private final Declarations lookup;
  private final SortedMap<String, String> asked = new TreeMap<>();

  public WatchedDeclarations(Declarations lookup) {
    this.lookup = lookup;
  }

  /** What was asked, each ask with the digest of its answer. */
  public SortedMap<String, String> asked() {
    return Collections.unmodifiableSortedMap(new TreeMap<>(asked));
  }

  /** Whether every ask gives the same answer on {@code lookup} as it did. */
  public static boolean holds(Declarations lookup, Map<String, String> asked) {
    return asked.entrySet().stream()
        .allMatch(each -> each.getValue().equals(answer(lookup, each.getKey())));
  }

  @Override
  public List<Declaration> named(String namespace, String name) {
    return note(NAMED + " " + namespace + " " + name, lookup.named(namespace, name));
  }

  @Override
  public Optional<Scope> scope(String id) {
    return note(SCOPE + " " + id, lookup.scope(id));
  }

  @Override
  public List<String> aliased(String alias) {
    return note(ALIASED + " " + alias, lookup.aliased(alias));
  }

  @Override
  public boolean declares(String id) {
    return note(DECLARES + " " + id, lookup.declares(id));
  }

  private <T> T note(String ask, T answer) {
    asked.put(ask, Sha256.of(String.valueOf(answer)));
    return answer;
  }

  private static String answer(Declarations lookup, String ask) {
    String[] parts = ask.split(" ", 3);
    Object answer =
        switch (parts[0]) {
          case NAMED -> lookup.named(parts[1], parts[2]);
          case SCOPE -> lookup.scope(ask.substring(SCOPE.length() + 1));
          case ALIASED -> lookup.aliased(ask.substring(ALIASED.length() + 1));
          case DECLARES -> lookup.declares(ask.substring(DECLARES.length() + 1));
          default -> throw new IllegalArgumentException("Unknown ask " + ask);
        };
    return Sha256.of(String.valueOf(answer));
  }
}
