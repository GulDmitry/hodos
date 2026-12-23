package dev.hodos.adapter.profile;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

record ManifestFacts(List<Prefix> prefixes, Map<String, String> aliases) {

  ManifestFacts {
    prefixes = List.copyOf(prefixes);
    aliases = Map.copyOf(aliases);
  }

  Map<String, String> namespaces() {
    return prefixes.stream()
        .collect(
            Collectors.toUnmodifiableMap(Prefix::prefix, Prefix::namespace, (first, _) -> first));
  }
}
