package dev.hodos.adapter.openspec;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.profile.Profiles;
import dev.hodos.adapter.profile.Reading;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OpenSpecProfileTest {

  @TempDir private Path root;

  @Test
  void twoRequirementsWithThreeScenariosGiveCapabilityRequirementsAndScenariosWithHeadingPaths() {
    Reading reading =
        new Profiles()
            .reader("openspec", root)
            .read(
                new TreeMap<>(
                    Map.of(
                        "openspec/specs/check/spec.md",
                        """
                        # check Specification

                        ## Purpose
                        Holds the gates.

                        ## Requirements

                        ### Requirement: A link reaches a file
                        Every link SHALL reach a file.
                        #### Scenario: A broken link
                        - **WHEN** a page links a missing file
                        - **THEN** one finding names the link

                        #### Scenario: A link to a folder
                        - **WHEN** a page links a folder
                        - **THEN** nothing is reported

                        ### Requirement: A page is reachable
                        Every page SHALL be reached from a root.
                        #### Scenario: An orphan page
                        - **WHEN** no page links the notes
                        - **THEN** one finding names the notes
                        """)));

    assertThat(reading.facts().nodes())
        .extracting(Node::id, Node::kind, node -> node.fields().get("path"))
        .containsExactlyInAnyOrder(
            tuple(
                new CanonicalId("check#capability:check"),
                NodeKind.CAPABILITY,
                "check Specification"),
            tuple(
                new CanonicalId("check#requirement:a-link-reaches-a-file"),
                NodeKind.REQUIREMENT,
                "check Specification > Requirements > Requirement: A link reaches a file"),
            tuple(
                new CanonicalId("check#requirement:a-page-is-reachable"),
                NodeKind.REQUIREMENT,
                "check Specification > Requirements > Requirement: A page is reachable"),
            tuple(
                new CanonicalId("check#requirement:a-link-reaches-a-file/a-broken-link"),
                NodeKind.SCENARIO,
                "check Specification > Requirements > Requirement: A link reaches a file"
                    + " > Scenario: A broken link"),
            tuple(
                new CanonicalId("check#requirement:a-link-reaches-a-file/a-link-to-a-folder"),
                NodeKind.SCENARIO,
                "check Specification > Requirements > Requirement: A link reaches a file"
                    + " > Scenario: A link to a folder"),
            tuple(
                new CanonicalId("check#requirement:a-page-is-reachable/an-orphan-page"),
                NodeKind.SCENARIO,
                "check Specification > Requirements > Requirement: A page is reachable"
                    + " > Scenario: An orphan page"));
  }

  @Test
  void glossaryRowGivesTermNodeCarryingItsTitleAliasesAndDefinition() {
    Reading reading =
        new Profiles()
            .reader("openspec", root)
            .read(
                new TreeMap<>(
                    Map.of(
                        "openspec/glossary.md",
                        """
                        # Glossary

                        | Term | Aliases | Definition |
                        |------|---------|------------|
                        | ledger | book, journal | The book of all postings. |
                        """)));

    assertThat(reading.facts().nodes())
        .extracting(
            Node::id,
            Node::span,
            node -> node.fields().get("title"),
            node -> node.fields().get("aliases"),
            node -> node.fields().get("definition"))
        .containsExactly(
            tuple(
                new CanonicalId("#term:ledger"),
                new Span("openspec/glossary.md", 5, 5),
                "ledger",
                "book, journal",
                "The book of all postings."));
    assertThat(reading.facts().diagnostics()).isEmpty();
  }
}
