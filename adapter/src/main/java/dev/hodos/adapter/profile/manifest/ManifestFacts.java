package dev.hodos.adapter.profile.manifest;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record ManifestFacts(List<Prefix> prefixes, Map<String, String> aliases) {

  public ManifestFacts {
    prefixes = List.copyOf(prefixes);
    aliases = Map.copyOf(aliases);
  }

  public Map<String, String> namespaces() {
    return prefixes.stream()
        .collect(
            Collectors.toUnmodifiableMap(Prefix::prefix, Prefix::namespace, (first, _) -> first));
  }
}
