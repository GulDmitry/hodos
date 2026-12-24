package dev.hodos.adapter.openspec;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.profile.Profiles;
import dev.hodos.adapter.profile.Reading;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CapabilityPurposeTest {

  @TempDir private Path root;

  @Test
  void capabilityCarriesTheTextUnderItsPurpose() {
    Reading reading =
        new Profiles()
            .reader("openspec", root)
            .read(
                new TreeMap<>(
                    Map.of(
                        "specs/check/spec.md",
                        """
                        # check Specification

                        ## Purpose
                        Holds the gates
                        over a tree.

                        ## Requirements

                        ### Requirement: A link reaches a file
                        Every link SHALL reach a file.
                        """)));

    assertThat(reading.facts().nodes())
        .extracting(Node::id, node -> node.fields().get("purpose"))
        .containsExactly(
            tuple(new CanonicalId("check#capability:check"), "Holds the gates\nover a tree."),
            tuple(new CanonicalId("check#requirement:a-link-reaches-a-file"), null));
  }

  @Test
  void purposeHeadingBelowLevelTwoGivesTheCapabilityNoPurpose() {
    Reading reading =
        new Profiles()
            .reader("openspec", root)
            .read(
                new TreeMap<>(
                    Map.of(
                        "specs/check/spec.md",
                        """
                        # check Specification

                        ## Requirements

                        ### Requirement: A link reaches a file
                        Every link SHALL reach a file.

                        #### Purpose
                        Not the capability's.
                        """)));

    assertThat(reading.facts().nodes())
        .extracting(Node::id, node -> node.fields().containsKey("purpose"))
        .containsExactly(
            tuple(new CanonicalId("check#capability:check"), false),
            tuple(new CanonicalId("check#requirement:a-link-reaches-a-file"), false));
  }

  @Test
  void specTitledInWordsGivesTheCapabilityOfItsFolderAndNoUnmatchedStructure() {
    Reading reading =
        new Profiles()
            .reader("openspec", root)
            .read(
                new TreeMap<>(
                    Map.of(
                        "openspec/specs/cli-init/spec.md",
                        """
                        # CLI Init Specification

                        ## Purpose
                        Sets a project up.
                        """)));

    assertThat(reading.facts().nodes())
        .extracting(Node::id, Node::kind)
        .containsExactly(
            tuple(new CanonicalId("cli-init#capability:cli-init"), NodeKind.CAPABILITY));
    assertThat(reading.facts().diagnostics()).isEmpty();
  }
}
