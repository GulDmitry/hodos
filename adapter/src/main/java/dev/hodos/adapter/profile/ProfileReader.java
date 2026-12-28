package dev.hodos.adapter.profile;

import dev.hodos.adapter.markdown.MarkdownReader;
import dev.hodos.adapter.profile.coverage.RuleCoverage;
import dev.hodos.adapter.profile.declare.TreeNodes;
import dev.hodos.adapter.profile.hook.Hook;
import dev.hodos.adapter.profile.manifest.ManifestFacts;
import dev.hodos.adapter.profile.mention.Links;
import dev.hodos.core.graph.Declarations;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.PageDeclarations;
import dev.hodos.core.profile.MentionRule;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.profile.Profile;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class ProfileReader {

  private final TreeNodes nodes;
  private final TreeReads reads;
  private final SortedSet<String> rules;
  private final Set<NodeKind> kinds;
  private final Set<String> allowed;
  private final List<MentionRule> codeMentions;

  public ProfileReader(Profile profile, List<Hook> hooks) {
    MarkdownReader pages = new MarkdownReader();
    nodes = new TreeNodes(profile, hooks);
    reads = new TreeReads(pages, nodes, new Links(profile));
    rules = Collections.unmodifiableSortedSet(new RuleCoverage(profile).rules());
    Set<NodeKind> all = EnumSet.copyOf(pages.kinds());
    profile.nodes().stream().map(NodeRule::kind).forEach(all::add);
    hooks.forEach(hook -> all.addAll(hook.kinds()));
    kinds = Collections.unmodifiableSet(all);
    allowed =
        profile.mentions().text().stream()
            .flatMap(mention -> mention.allow().stream())
            .collect(Collectors.toUnmodifiableSet());
    codeMentions = profile.codeMentions();
  }

  public Set<NodeKind> kinds() {
    return kinds;
  }

  public List<MentionRule> codeMentions() {
    return codeMentions;
  }

  public Set<String> allowed() {
    return allowed;
  }

  public SortedSet<String> rules() {
    return rules;
  }

  public Reading read(SortedMap<String, String> files) {
    return reads.read(files);
  }

  public List<String> manifestPaths(Collection<String> files) {
    return nodes.manifestPaths(files);
  }

  public ManifestFacts manifests(SortedMap<String, String> manifestFiles) {
    return nodes.manifests(manifestFiles);
  }

  /** What one page declares; reads that page alone. */
  public PageDeclarations declarations(String path, String text, ManifestFacts manifests) {
    return reads.declarations(path, text, manifests);
  }

  /** One page read alone, its names resolved against {@code lookup}. */
  public Reading page(String path, String text, ManifestFacts manifests, Declarations lookup) {
    return reads.page(path, text, manifests, lookup);
  }

  public SortedMap<String, String> aliases(SortedMap<String, String> files) {
    return new TreeMap<>(nodes.declared(files).manifests().aliases());
  }
}
