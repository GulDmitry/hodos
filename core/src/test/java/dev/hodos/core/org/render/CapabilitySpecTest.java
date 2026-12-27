package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import java.util.List;
import org.junit.jupiter.api.Test;

class CapabilitySpecTest {

  @Test
  void capabilityWithNoWrittenPurposeCarriesOneMarker() {
    Capability capability =
        new Capability(
            "order",
            List.of(new Fact("#entity:Order", NodeKind.ENTITY, "Order", "a/B.src", "", "Order")),
            List.of());

    assertThat(CapabilitySpec.render(capability))
        .startsWith("# order Specification\n\n## Purpose\n\n" + CapabilitySpec.NO_PURPOSE)
        .contains("## Requirements", "(facts.md)")
        .doesNotContain("### Requirement");
  }

  @Test
  void purposeIsTheDescriptionItsEntityCarries() {
    Capability capability =
        new Capability(
            "order",
            List.of(
                new Fact(
                    "#entity:Order",
                    NodeKind.ENTITY,
                    "Order",
                    "a/B.src",
                    "A buyer's order.",
                    "Order")),
            List.of());

    assertThat(CapabilitySpec.render(capability))
        .contains("## Purpose\n\nA buyer's order.\n")
        .doesNotContain(CapabilitySpec.NO_PURPOSE);
  }
}
