package dev.hodos.adapter.profile;

import dev.hodos.adapter.markdown.MarkdownReader;
import dev.hodos.adapter.profile.declare.DeclaredTree;
import dev.hodos.adapter.profile.declare.TreeNodes;
import dev.hodos.adapter.profile.manifest.ManifestFacts;
import dev.hodos.adapter.profile.mention.Linked;
import dev.hodos.adapter.profile.mention.Links;
import dev.hodos.core.graph.Declarations;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.PageDeclarations;
import dev.hodos.core.graph.Resolver;
import dev.hodos.core.graph.ScopeGraph;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class TreeReads {

  private final MarkdownReader pages;
  private final TreeNodes nodes;
  private final Links links;

  TreeReads(MarkdownReader pages, TreeNodes nodes, Links links) {
    this.pages = pages;
    this.nodes = nodes;
    this.links = links;
  }

  Reading read(SortedMap<String, String> files) {
    Fragment read =
        joined(
            files.entrySet().stream()
                .filter(file -> file.getKey().endsWith(".md"))
                .map(file -> pages.read(file.getKey(), file.getValue())));
    DeclaredTree declared = nodes.declared(files);
    Resolver resolver =
        new Resolver(
            new ScopeGraph(
                declared.files().stream().flatMap(file -> file.chain().stream()).toList(),
                declared.declarations()));
    List<Linked> linked =
        declared.files().stream()
            .map(file ->
                links.link(
                    file, resolver, declared.manifests().namespaces(file.file().tree().file())))
            .toList();
    Fragment facts =
        joined(Stream.concat(Stream.of(declared.facts()), linked.stream().map(Linked::facts)));
    SortedSet<String> fired = new TreeSet<>();
    declared.files().forEach(file -> fired.addAll(file.ruled().fired()));
    linked.forEach(file -> fired.addAll(file.fired()));
    return new Reading(read, facts, fired);
  }

  /** What one page declares; reads that page alone. */
  PageDeclarations declarations(String path, String text, ManifestFacts manifests) {
    return nodes.roled(path, text).stream()
        .map(file -> nodes.declare(file, manifests))
        .map(declared ->
            new PageDeclarations(
                declared.chain(),
                declared.declarations(),
                declared.nodes().stream()
                    .map(node -> node.id().value())
                    .collect(Collectors.toCollection(TreeSet::new))))
        .findFirst()
        .orElse(PageDeclarations.NONE);
  }

  /** One page read alone, its names resolved against {@code lookup}. */
  Reading page(String path, String text, ManifestFacts manifests, Declarations lookup) {
    Fragment read =
        path.endsWith(".md")
            ? pages.read(path, text)
            : new Fragment(List.of(), List.of(), List.of());
    Resolver resolver = new Resolver(new ScopeGraph(lookup));
    List<Fragment> facts = new ArrayList<>();
    SortedSet<String> fired = new TreeSet<>();
    nodes.roled(path, text).stream()
        .map(file -> nodes.declare(file, manifests))
        .forEach(declared -> {
          Linked linked = links.link(declared, resolver, manifests.namespaces(path));
          facts.add(nodes.facts(declared, manifests, lookup));
          facts.add(linked.facts());
          fired.addAll(declared.ruled().fired());
          fired.addAll(linked.fired());
        });
    return new Reading(read, joined(facts.stream()), fired);
  }

  private static Fragment joined(Stream<Fragment> fragments) {
    List<Fragment> all = fragments.toList();
    return new Fragment(
        all.stream().flatMap(each -> each.nodes().stream()).toList(),
        all.stream().flatMap(each -> each.edges().stream()).toList(),
        all.stream().flatMap(each -> each.diagnostics().stream()).toList());
  }
}
