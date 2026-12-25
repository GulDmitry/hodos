package dev.hodos.core.profile;

import java.util.List;

/**
 * A format described as data: the rules a profile file holds once it loaded. A pattern is its text;
 * every pattern compiled when the profile loaded. A hook is the name of the Java code it needs.
 */
public record Profile(
    String name,
    List<FileSelector> files,
    List<IgnoreRule> ignores,
    List<ScopeRule> scopes,
    List<Namespace> namespaces,
    List<NodeRule> nodes,
    List<MentionRule> mentions,
    List<MentionRule> codeMentions,
    List<String> hooks) {

  public Profile {
    files = List.copyOf(files);
    ignores = List.copyOf(ignores);
    scopes = List.copyOf(scopes);
    namespaces = List.copyOf(namespaces);
    nodes = List.copyOf(nodes);
    mentions = List.copyOf(mentions);
    codeMentions = List.copyOf(codeMentions);
    hooks = List.copyOf(hooks);
  }
}
