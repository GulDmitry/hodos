package dev.hodos.core.graph;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/** A lookup held in memory: for a tree that fits, and for the arms and tests that build one. */
public final class MemoryDeclarations implements Declarations {

  private static final Comparator<Declaration> ORDER =
      Comparator.comparing((Declaration declaration) -> declaration.node().id())
          .thenComparing(Declaration::namespace)
          .thenComparing(Declaration::name)
          .thenComparing(declaration -> declaration.node().span());

  private final Map<String, Scope> scopes;
  private final Map<String, List<Declaration>> declarations;
  private final Set<String> ids;

  public MemoryDeclarations(Collection<Scope> scopes, Collection<Declaration> declarations) {
    this(
        scopes,
        declarations,
        declarations.stream().map(declaration -> declaration.node().id().value()).toList());
  }

  public MemoryDeclarations(
      Collection<Scope> scopes, Collection<Declaration> declarations, Collection<String> ids) {
    Map<String, Scope> byId = new TreeMap<>();
    scopes.forEach(scope -> byId.putIfAbsent(scope.id(), scope));
    this.scopes = Collections.unmodifiableMap(byId);
    this.ids = Set.copyOf(ids);
    this.declarations =
        declarations.stream()
            .sorted(ORDER)
            .collect(
                Collectors.toMap(
                    declaration ->
                        declaration.namespace()
                            + " "
                            + declaration.node().id()
                            + " "
                            + declaration.name(),
                    Function.identity(),
                    (first, _) -> first,
                    LinkedHashMap::new))
            .values()
            .stream()
            .collect(
                Collectors.groupingBy(
                    declaration -> key(declaration.namespace(), declaration.name()),
                    Collectors.toUnmodifiableList()));
  }

  /** The lookup of every page's declarations, the first scope of an id kept. */
  public static MemoryDeclarations of(Collection<PageDeclarations> pages) {
    return new MemoryDeclarations(
        pages.stream().flatMap(page -> page.scopes().stream()).toList(),
        pages.stream().flatMap(page -> page.declarations().stream()).toList(),
        pages.stream().flatMap(page -> page.ids().stream()).toList());
  }

  @Override
  public List<Declaration> named(String namespace, String name) {
    return declarations.getOrDefault(key(namespace, name), List.of());
  }

  @Override
  public Optional<Scope> scope(String id) {
    return Optional.ofNullable(scopes.get(id));
  }

  @Override
  public List<String> aliased(String alias) {
    return scopes.values().stream()
        .filter(scope -> scope.alias().equals(alias))
        .map(Scope::id)
        .toList();
  }

  @Override
  public boolean declares(String id) {
    return ids.contains(id);
  }

  private static String key(String namespace, String name) {
    return namespace + " " + (TermName.NAMESPACE.equals(namespace) ? TermName.folded(name) : name);
  }
}
