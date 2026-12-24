package dev.hodos.adapter.profile.suggest;

import java.util.stream.Collectors;

public final class Draft {

  public String text(Counts counts) {
    String roles =
        counts.roles().entrySet().stream()
            .filter(role -> !Counts.PAGE.equals(role.getKey()))
            .map(role ->
                "  - { id: %1$s, glob: '**/*.md', header: '^<!--\\s*%1$s\\b' }  # %2$d\n"
                    .formatted(role.getKey(), role.getValue()))
            .collect(Collectors.joining());
    String nodes =
        counts.nodes().isEmpty()
            ? "nodes: []\n"
            : counts.nodes().entrySet().stream()
                .map(rule -> "  - %s  # %d\n".formatted(rule.getKey(), rule.getValue()))
                .collect(Collectors.joining("", "nodes:\n", ""));
    return """
    # Drafted by `hodos profile suggest`: each rule ends with the count it matched; kinds and roles are guesses.
    profile: draft
    version: 1
    schema: hodos-profile/1
    files:
    %s  - { id: page, glob: '**/*.md' }  # %d
    %s\
    """
        .formatted(roles, counts.roles().getOrDefault(Counts.PAGE, 0), nodes);
  }
}
