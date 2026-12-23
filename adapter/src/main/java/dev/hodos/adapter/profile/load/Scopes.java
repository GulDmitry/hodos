package dev.hodos.adapter.profile.load;

import dev.hodos.core.graph.Scope;
import dev.hodos.core.profile.Namespace;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.profile.ScopeRule;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class Scopes {

  private final Map<String, ScopeRule> rules;
  private final Map<String, Namespace> namespaces;

  public Scopes(Profile profile) {
    rules =
        profile.scopes().stream()
            .collect(
                Collectors.toMap(
                    ScopeRule::name, Function.identity(), (first, _) -> first, LinkedHashMap::new));
    namespaces =
        profile.namespaces().stream()
            .collect(Collectors.toMap(Namespace::name, Function.identity()));
  }

  public List<Scope> chain(String file, String role, Map<String, String> aliases) {
    List<ScopeRule> chain = ruleChain(role);
    List<Scope> scopes = new ArrayList<>();
    for (int i = 0; i < chain.size(); i++) {
      ScopeRule rule = chain.get(i);
      String id = ScopeIds.id(rule, file);
      Optional<String> parent =
          i + 1 < chain.size()
              ? Optional.of(ScopeIds.id(chain.get(i + 1), file))
              : Optional.empty();
      scopes.add(
          new Scope(id, parent, rule.exports(), aliases.getOrDefault(id, ScopeIds.alias(id))));
    }
    return scopes;
  }

  public Optional<String> instance(String rule, String file, String role) {
    return ruleChain(role).stream()
        .filter(each -> each.name().equals(rule))
        .findFirst()
        .map(each -> ScopeIds.id(each, file));
  }

  boolean holds(String rule, String role) {
    return ruleChain(role).stream().anyMatch(each -> each.name().equals(rule));
  }

  public String declaredIn(String namespace, String file, String role) {
    return scopeOf(namespace, Namespace::declaredIn, file, role);
  }

  public String reach(String namespace, String file, String role) {
    return scopeOf(namespace, Namespace::reach, file, role);
  }

  private String scopeOf(
      String namespace, Function<Namespace, String> pick, String file, String role) {
    return Optional.ofNullable(namespaces.get(namespace))
        .flatMap(declared -> instance(pick.apply(declared), file, role))
        .orElse(file);
  }

  private List<ScopeRule> ruleChain(String role) {
    return rules.values().stream()
        .map(this::ancestry)
        .filter(ancestry -> ancestry.stream().allMatch(rule -> ScopeIds.applies(rule, role)))
        .max(Comparator.comparingInt(List::size))
        .orElse(List.of());
  }

  private List<ScopeRule> ancestry(ScopeRule rule) {
    List<ScopeRule> ancestry = new ArrayList<>();
    Optional<ScopeRule> next = Optional.of(rule);
    while (next.isPresent() && !ancestry.contains(next.get())) {
      ancestry.add(next.get());
      next = next.get().parent().map(rules::get);
    }
    return ancestry;
  }
}
