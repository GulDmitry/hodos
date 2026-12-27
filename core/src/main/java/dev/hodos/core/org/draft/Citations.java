package dev.hodos.core.org.draft;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * The citation gate: a drafted body names, in backticks, only identifiers a fact it cites holds,
 * whole or as a trailing segment after a colon, a dot or a slash.
 */
final class Citations {

  static final String GATE = "citation";

  private static final String SEPARATORS = ":./";
  private static final Pattern NAMED = Pattern.compile("`([^`]+)`");

  private Citations() {}

  static Optional<String> uncited(Drafts.Requirement requirement) {
    return NAMED
        .matcher(requirement.body())
        .results()
        .map(found -> found.group(1))
        .filter(named -> requirement.cites().stream().noneMatch(cite -> holds(cite, named)))
        .findFirst();
  }

  private static boolean holds(String cite, String named) {
    return cite.equals(named)
        || SEPARATORS.chars().anyMatch(separator -> cite.endsWith((char) separator + named));
  }
}
