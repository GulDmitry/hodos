package dev.hodos.core.org.render;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecFormat;

/**
 * The OpenSpec skeleton of a capability. Its purpose is the description its entity carries, else a
 * marker; no requirement is invented.
 */
final class CapabilitySpec {

  static final String NO_PURPOSE = "The purpose is not written yet: a person writes it.";

  private final SpecFormat format;

  CapabilitySpec(SpecFormat format) {
    this.format = format;
  }

  String render(Capability capability) {
    String purpose =
        capability.facts().stream()
            .filter(fact -> fact.kind() == NodeKind.ENTITY && !fact.summary().isBlank())
            .map(Fact::summary)
            .findFirst()
            .orElse(NO_PURPOSE);
    return format.page(
        capability.name(),
        purpose,
        "No requirement is written here yet. The [facts the code holds](facts.md) list what a"
            + " requirement can specify.");
  }
}
