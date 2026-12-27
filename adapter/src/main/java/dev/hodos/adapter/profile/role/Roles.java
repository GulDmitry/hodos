package dev.hodos.adapter.profile.role;

import dev.hodos.adapter.markdown.DocumentTreeBuilder;
import dev.hodos.adapter.profile.manifest.Manifest;
import dev.hodos.adapter.profile.manifest.ManifestFacts;
import dev.hodos.core.profile.Namespace;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.profile.ScopeRule;
import dev.hodos.core.profile.Source;
import dev.hodos.core.tree.DocumentTree;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class Roles {

  private final DocumentTreeBuilder documents = new DocumentTreeBuilder();
  private final FileSelectors selectors;
  private final Manifest manifest;
  private final Set<String> manifests;

  public Roles(Profile profile) {
    selectors = new FileSelectors(profile);
    manifest = new Manifest(profile);
    manifests =
        Stream.concat(
                profile.namespaces().stream().map(Namespace::prefixes),
                profile.scopes().stream().map(ScopeRule::alias))
            .flatMap(Optional::stream)
            .map(Source::file)
            .collect(Collectors.toSet());
  }

  public List<Roled> roled(SortedMap<String, String> files) {
    return files.entrySet().stream()
        .flatMap(file -> {
          DocumentTree tree =
              file.getKey().endsWith(".md")
                  ? documents.read(file.getKey(), file.getValue())
                  : new DocumentTree(file.getKey(), Optional.empty(), List.of());
          return selectors.role(tree).stream().map(role -> new Roled(tree, role, file.getValue()));
        })
        .toList();
  }

  /** The files that may hold a manifest, by their path alone. */
  public List<String> manifestPaths(Collection<String> files) {
    return files.stream()
        .filter(file -> selectors.idsOf(file).stream().anyMatch(manifests::contains))
        .toList();
  }

  public ManifestFacts manifests(List<Roled> files) {
    List<ManifestFacts> read =
        files.stream()
            .filter(file -> manifests.contains(file.role().id()))
            .map(file -> manifest.read(file.tree().file(), file.role().id(), file.text()))
            .toList();
    Map<String, String> aliases = new HashMap<>();
    read.forEach(facts -> aliases.putAll(facts.aliases()));
    return new ManifestFacts(
        read.stream().flatMap(facts -> facts.prefixes().stream()).toList(), aliases);
  }
}
