package dev.hodos.adapter.profile;

import dev.hodos.adapter.markdown.MarkdownReader;
import dev.hodos.adapter.profile.coverage.RuleCoverage;
import dev.hodos.adapter.profile.declare.DeclaredTree;
import dev.hodos.adapter.profile.declare.TreeNodes;
import dev.hodos.adapter.profile.hook.Hook;
import dev.hodos.adapter.profile.mention.Linked;
import dev.hodos.adapter.profile.mention.Links;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Resolver;
import dev.hodos.core.graph.ScopeGraph;
import dev.hodos.core.profile.MentionRule;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.profile.Profile;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class ProfileReader {

  private final MarkdownReader pages = new MarkdownReader();
  private final TreeNodes nodes;
  private final Links links;
  private final SortedSet<String> rules;
  private final Set<NodeKind> kinds;
  private final Set<String> allowed;
  private final List<MentionRule> codeMentions;

  public ProfileReader(Profile profile, List<Hook> hooks) {
    nodes = new TreeNodes(profile, hooks);
    links = new Links(profile);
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

  public SortedMap<String, String> aliases(SortedMap<String, String> files) {
    return new TreeMap<>(nodes.declared(files).manifests().aliases());
  }

  private static Fragment joined(Stream<Fragment> fragments) {
    List<Fragment> all = fragments.toList();
    return new Fragment(
        all.stream().flatMap(each -> each.nodes().stream()).toList(),
        all.stream().flatMap(each -> each.edges().stream()).toList(),
        all.stream().flatMap(each -> each.diagnostics().stream()).toList());
  }
}
