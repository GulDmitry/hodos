package dev.hodos.adapter.profile.load;

import dev.hodos.core.profile.Namespace;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.profile.Profile;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

final class NamespaceChains {

  List<String> problems(Profile profile) {
    Scopes scopes = new Scopes(profile);
    Map<String, Namespace> namespaces =
        profile.namespaces().stream()
            .collect(Collectors.toMap(Namespace::name, Function.identity()));
    return IntStream.range(0, profile.nodes().size())
        .boxed()
        .flatMap(i -> problems(i, profile.nodes().get(i), namespaces, scopes))
        .toList();
  }

  private static Stream<String> problems(
      int index, NodeRule rule, Map<String, Namespace> namespaces, Scopes scopes) {
    return rule.namespace().map(namespaces::get).stream()
        .flatMap(namespace ->
            Stream.of(
                    new Named("is declared in", namespace.declaredIn()),
                    new Named("reaches", namespace.reach()))
                .filter(named -> !scopes.holds(named.scope(), rule.in()))
                .map(named ->
                    ("/nodes/%d/namespace: namespace `%s` %s scope `%s`,"
                            + " which holds no file of role `%s`")
                        .formatted(
                            index, namespace.name(), named.verb(), named.scope(), rule.in())));
  }

  private record Named(String verb, String scope) {}
}
