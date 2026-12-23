package dev.hodos.core.profile;

import java.util.List;

/**
 * A format described as data: the rules a profile file holds once it loaded. A pattern is its text;
 * every pattern compiled when the profile loaded.
 */
public record Profile(
    String name,
    int version,
    List<FileSelector> files,
    List<IgnoreRule> ignores,
    List<String> namespaces,
    List<NodeRule> nodes,
    List<MentionRule> mentions) {

  public Profile {
    files = List.copyOf(files);
    ignores = List.copyOf(ignores);
    namespaces = List.copyOf(namespaces);
    nodes = List.copyOf(nodes);
    mentions = List.copyOf(mentions);
  }
}
