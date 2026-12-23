package dev.hodos.adapter.openspec;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.profile.Profiles;
import dev.hodos.adapter.profile.Reading;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.nio.file.Path;
import java.util.List;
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

  @Test
  void scenarioCarriesEachWhenAndThenClause() {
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
                        #### Scenario: A broken link
                        - **AND** nothing came before
                        - **WHEN** a page links a missing file
                        - **AND** the page is a root
                        - **THEN** one finding names the link
                        - a note

                        #### Scenario: A link to a folder
                        - **WHEN** a page links a folder
                        - **THEN** nothing is reported
                        """)));

    assertThat(reading.facts().nodes())
        .filteredOn(node -> node.kind() == NodeKind.SCENARIO)
        .extracting(Node::id, node -> node.fields().get("when"), node -> node.fields().get("then"))
        .containsExactly(
            tuple(
                new CanonicalId("check#requirement:a-link-reaches-a-file/a-broken-link"),
                "a page links a missing file\nthe page is a root",
                "one finding names the link"),
            tuple(
                new CanonicalId("check#requirement:a-link-reaches-a-file/a-link-to-a-folder"),
                "a page links a folder",
                "nothing is reported"));
  }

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
  void archivedChangePointsAtTheRequirementItModifiedAndTheOneItAdded() {
    Reading reading =
        new Profiles()
            .reader("openspec", root)
            .read(
                new TreeMap<>(
                    Map.of(
                        "openspec/changes/archive/2026-01-01-abc-42/proposal.md",
                        "# abc-42: a link reaches a file\n\n## Why\n\nLinks broke.\n",
                        "openspec/changes/archive/2026-01-01-abc-42/specs/check/spec.md",
                        """
                        ## MODIFIED Requirements

                        ### Requirement: A link reaches a file
                        Every link SHALL reach a file.

                        ## ADDED Requirements

                        ### Requirement: A page is reachable
                        Every page SHALL be reached from a root.
                        """)));

    assertThat(reading.facts().nodes())
        .extracting(Node::id, Node::kind)
        .containsExactly(
            tuple(
                new CanonicalId("openspec/changes/archive#change:2026-01-01-abc-42"),
                NodeKind.CHANGE));
    assertThat(reading.facts().edges())
        .extracting(Edge::from, Edge::kind, Edge::to)
        .containsExactlyInAnyOrder(
            tuple(
                new CanonicalId("openspec/changes/archive#change:2026-01-01-abc-42"),
                EdgeKind.SPECIFIES,
                new CanonicalId("check#requirement:a-link-reaches-a-file")),
            tuple(
                new CanonicalId("openspec/changes/archive#change:2026-01-01-abc-42"),
                EdgeKind.SPECIFIES,
                new CanonicalId("check#requirement:a-page-is-reachable")));
  }

  @Test
  void renamedRequirementPointsTheChangeAtItsNewIdNamingTheOldOne() {
    Reading reading =
        new Profiles()
            .reader("openspec", root)
            .read(
                new TreeMap<>(
                    Map.of(
                        "openspec/changes/abc-45/specs/check/spec.md",
                        """
                        ## RENAMED Requirements

                        - FROM: `### Requirement: Old rule`
                        - Kept for its readers.
                        - TO: `### Requirement: New rule`
                        - FROM: `### Requirement: Lost rule`
                        """)));

    assertThat(reading.facts().edges())
        .extracting(Edge::kind, Edge::to, Edge::attributes)
        .containsExactly(
            tuple(
                EdgeKind.SPECIFIES,
                new CanonicalId("check#requirement:new-rule"),
                Map.of("renamed-from", "check#requirement:old-rule")));
  }

  @Test
  void deltaNamingNoRequirementOrFromNoChangeGivesUnresolvedEdgeAndOneDanglingReferenceEach() {
    Reading reading =
        new Profiles()
            .reader("openspec", root)
            .read(
                new TreeMap<>(
                    Map.of(
                        "openspec/specs/links/spec.md",
                        """
                        # links Specification

                        ## Requirements

                        ### Requirement: A link reaches a file
                        Every link SHALL reach a file.
                        """,
                        "openspec/changes/abc-43/proposal.md",
                        "# abc-43: links\n",
                        "openspec/changes/abc-43/specs/links/spec.md",
                        """
                        ## MODIFIED Requirements

                        ### Requirement: A link reaches a file
                        Every link SHALL reach a file.

                        ### Requirement: A page is gone
                        No page SHALL be gone.
                        """,
                        "openspec/changes/abc-44/specs/links/spec.md",
                        """
                        ## MODIFIED Requirements

                        ### Requirement: A link reaches a file
                        Every link SHALL reach a file.
                        """)));

    assertThat(reading.facts().edges())
        .extracting(Edge::from, Edge::to, Edge::resolved)
        .containsExactlyInAnyOrder(
            tuple(
                new CanonicalId("openspec/changes#change:abc-43"),
                new CanonicalId("links#requirement:a-link-reaches-a-file"),
                true),
            tuple(
                new CanonicalId("openspec/changes#change:abc-43"),
                new CanonicalId("links#requirement:a-page-is-gone"),
                false),
            tuple(
                new CanonicalId("openspec/changes#change:abc-44"),
                new CanonicalId("links#requirement:a-link-reaches-a-file"),
                false));
    assertThat(reading.facts().diagnostics())
        .containsExactlyInAnyOrder(
            new Diagnostic(
                "dangling-reference",
                "Requirement: A page is gone",
                List.of(new Span("openspec/changes/abc-43/specs/links/spec.md", 6, 6))),
            new Diagnostic(
                "dangling-reference",
                "Requirement: A link reaches a file",
                List.of(new Span("openspec/changes/abc-44/specs/links/spec.md", 3, 3))));
  }
}
