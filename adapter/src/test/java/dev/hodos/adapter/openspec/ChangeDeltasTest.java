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

class ChangeDeltasTest {

  @TempDir private Path root;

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
        .extracting(Node::id, Node::kind, node -> node.fields().get(Node.ARCHIVED))
        .containsExactly(
            tuple(
                new CanonicalId("openspec/changes/archive#change:2026-01-01-abc-42"),
                NodeKind.CHANGE,
                "true"));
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
  void requirementUnderRemovedPointsTheChangeAtItMarkedRemoved() {
    Reading reading =
        new Profiles()
            .reader("openspec", root)
            .read(
                new TreeMap<>(
                    Map.of(
                        "openspec/changes/abc-42/proposal.md",
                        "# abc-42: links go\n",
                        "openspec/changes/abc-42/specs/check/spec.md",
                        """
                        ## REMOVED Requirements

                        ### Requirement: A link reaches a file
                        """)));

    assertThat(reading.facts().edges())
        .extracting(Edge::to, Edge::attributes)
        .containsExactly(
            tuple(
                new CanonicalId("check#requirement:a-link-reaches-a-file"),
                Map.of(Edge.REMOVES, "true")));
    assertThat(reading.facts().nodes())
        .extracting(node -> node.fields().containsKey(Node.ARCHIVED))
        .containsExactly(false);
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

                        ## ADDED Requirements

                        ### Requirement: A page is new
                        Every page SHALL be new.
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
                false),
            tuple(
                new CanonicalId("openspec/changes#change:abc-44"),
                new CanonicalId("links#requirement:a-page-is-new"),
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
                List.of(new Span("openspec/changes/abc-44/specs/links/spec.md", 3, 3))),
            new Diagnostic(
                "dangling-reference",
                "Requirement: A page is new",
                List.of(new Span("openspec/changes/abc-44/specs/links/spec.md", 8, 8))));
  }

  @Test
  void proposalWithoutTitleGivesChangeNodeAndItsDeltaResolves() {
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
                        "openspec/changes/abc-46/proposal.md",
                        "## Why\n\nLinks broke.\n\n## What Changes\n\n- One rule.\n",
                        "openspec/changes/abc-46/specs/links/spec.md",
                        """
                        ## MODIFIED Requirements

                        ### Requirement: A link reaches a file
                        Every link SHALL reach a file.
                        """)));

    assertThat(reading.facts().nodes())
        .filteredOn(node -> node.kind() == NodeKind.CHANGE)
        .extracting(Node::id, Node::span)
        .containsExactly(
            tuple(
                new CanonicalId("openspec/changes#change:abc-46"),
                new Span("openspec/changes/abc-46/proposal.md", 1, 7)));
    assertThat(reading.facts().edges()).extracting(Edge::resolved).containsExactly(true);
    assertThat(reading.facts().diagnostics()).isEmpty();
  }

  @Test
  void requirementChangeAddsUnderTitledProposalGivesOneChangeNodeAndUnresolvedEdgeNoDiagnostic() {
    Reading reading =
        new Profiles()
            .reader("openspec", root)
            .read(
                new TreeMap<>(
                    Map.of(
                        "openspec/changes/abc-47/proposal.md",
                        "# abc-47: routes\n",
                        "openspec/changes/abc-47/specs/routes/spec.md",
                        """
                        ## ADDED Requirements

                        ### Requirement: A route is new
                        Every route SHALL be new.
                        """)));

    assertThat(reading.facts().edges())
        .extracting(Edge::to, Edge::resolved, Edge::attributes)
        .containsExactly(
            tuple(
                new CanonicalId("routes#requirement:a-route-is-new"),
                false,
                Map.of("declares", "true")));
    assertThat(reading.facts().nodes())
        .filteredOn(node -> node.kind() == NodeKind.CHANGE)
        .extracting(Node::id)
        .containsExactly(new CanonicalId("openspec/changes#change:abc-47"));
    assertThat(reading.facts().diagnostics()).isEmpty();
  }
}
