package dev.hodos.core.graph;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class ScopeGraph {

  private static final Comparator<Declaration> ORDER =
      Comparator.comparing((Declaration declaration) -> declaration.node().id())
          .thenComparing(Declaration::namespace)
          .thenComparing(Declaration::name)
          .thenComparing(declaration -> declaration.node().span());

  private final Map<String, Scope> scopes;
  private final Map<String, List<Declaration>> declarations;

  public ScopeGraph(Collection<Scope> scopes, Collection<Declaration> declarations) {
    Map<String, Scope> byId = new TreeMap<>();
    scopes.forEach(scope -> byId.putIfAbsent(scope.id(), scope));
    this.scopes = Collections.unmodifiableMap(byId);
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
    return scopes.values().stream()
        .filter(scope -> scope.alias().equals(alias))
        .map(Scope::id)
        .toList();
  }

  private Stream<Declaration> named(String namespace, String name) {
    return declarations.getOrDefault(key(namespace, name), List.of()).stream();
  }

  private static String key(String namespace, String name) {
    return namespace + " " + (TermName.NAMESPACE.equals(namespace) ? TermName.folded(name) : name);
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
    return Optional.ofNullable(scopes.get(scope)).map(Scope::exports).orElse(true);
  }

  private List<String> chain(String scope) {
    List<String> chain = new ArrayList<>();
    Optional<String> next = Optional.of(scope);
    while (next.isPresent() && !chain.contains(next.get())) {
      chain.add(next.get());
      next = Optional.ofNullable(scopes.get(next.get())).flatMap(Scope::parent);
    }
    return chain;
  }
}
