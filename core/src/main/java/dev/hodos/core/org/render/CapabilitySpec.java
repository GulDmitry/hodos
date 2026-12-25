package dev.hodos.core.org.render;

import dev.hodos.core.graph.NodeKind;

/**
 * The OpenSpec skeleton of a capability. Its purpose is the description its entity carries, else a
 * marker; no requirement is invented.
 */
final class CapabilitySpec {

  static final String NO_PURPOSE = "The purpose is not written yet: a person writes it.";

  private CapabilitySpec() {}

  static String render(Capability capability) {
    String purpose =
        capability.facts().stream()
            .filter(fact -> fact.kind() == NodeKind.ENTITY && !fact.summary().isBlank())
            .map(Fact::summary)
            .findFirst()
            .orElse(NO_PURPOSE);
    return "# "
        + capability.name()
        + " Specification\n\n## Purpose\n\n"
        + purpose
        + "\n\n## Requirements\n\nNo requirement is written here yet. The [facts the code holds]"
        + "(facts.md) list what a requirement can specify.\n";
  }
}
