package dev.hodos.core.graph;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Stream;

public final class ScopeGraph {

  private final Declarations declarations;

  public ScopeGraph(Collection<Scope> scopes, Collection<Declaration> declarations) {
    this(new MemoryDeclarations(scopes, declarations));
  }

  public ScopeGraph(Declarations declarations) {
    this.declarations = declarations;
  }

  public List<Declaration> visible(String from, String namespace, String name) {
    return nearest(chain(from), named(namespace, name));
  }

  public List<Declaration> inside(String scope, String from, String namespace, String name) {
    List<String> seen = chain(from);
    return nearest(
        chain(scope),
        named(namespace, name)
            .filter(declaration -> chain(declaration.scope()).contains(scope))
            .filter(declaration -> seen.contains(reach(declaration))));
  }

  public List<String> aliased(String alias) {
    return declarations.aliased(alias);
  }

  private Stream<Declaration> named(String namespace, String name) {
    return declarations.named(namespace, name).stream();
  }

  private List<Declaration> nearest(List<String> from, Stream<Declaration> candidates) {
    Map<Integer, List<Declaration>> byDistance = new TreeMap<>();
    candidates
        .filter(declaration -> from.contains(reach(declaration)))
        .forEach(declaration ->
            byDistance
                .computeIfAbsent(distance(from, declaration), _ -> new ArrayList<>())
                .add(declaration));
    return byDistance.values().stream().findFirst().orElse(List.of());
  }

  private int distance(List<String> from, Declaration declaration) {
    List<String> declared = chain(declaration.scope());
    return (int) from.stream().takeWhile(scope -> !declared.contains(scope)).count();
  }

  private String reach(Declaration declaration) {
    return chain(declaration.scope()).stream()
        .filter(scope -> scope.equals(declaration.reach()) || !exports(scope))
        .findFirst()
        .orElse(declaration.scope());
  }

  private boolean exports(String scope) {
    return declarations.scope(scope).map(Scope::exports).orElse(true);
  }

  private List<String> chain(String scope) {
    List<String> chain = new ArrayList<>();
    Optional<String> next = Optional.of(scope);
    while (next.isPresent() && !chain.contains(next.get())) {
      chain.add(next.get());
      next = declarations.scope(next.get()).flatMap(Scope::parent);
    }
    return chain;
  }
}
