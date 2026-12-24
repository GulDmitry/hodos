package dev.hodos.adapter.profile.manifest;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record ManifestFacts(List<Prefix> prefixes, Map<String, String> aliases) {

  public ManifestFacts {
    prefixes = List.copyOf(prefixes);
    aliases = Map.copyOf(aliases);
  }

  public Map<String, String> namespaces(String file) {
    return prefixes.stream()
        .sorted(
            Comparator.comparingInt((Prefix prefix) ->
                    file.startsWith(prefix.folder()) ? prefix.folder().length() : -1)
                .reversed())
        .collect(
            Collectors.toUnmodifiableMap(Prefix::prefix, Prefix::namespace, (first, _) -> first));
  }
}
