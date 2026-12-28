package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.Origin;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EdgeCasesTest {

  @Test
  void decisionGoverningTwoRequirementsDraftsOneDraftCaseTitledByItNamingBothAsGold() {
    List<Case> cases =
        new EdgeCases(Set.of(EdgeKind.GOVERNS))
            .draft(
                new TestEdgeTreeBuilder()
                    .edge(
                        "d#decision:use-a-store", EdgeKind.GOVERNS, "check#requirement:b", Map.of())
                    .edge(
                        "d#decision:use-a-store", EdgeKind.GOVERNS, "check#requirement:a", Map.of())
                    .edge("d#decision:use-a-store", EdgeKind.LINKS, "check#requirement:a", Map.of())
                    .tree());

    assertThat(cases)
        .containsExactly(
            new Case(
                "d-decision-use-a-store",
                "Use a store",
                List.of("check#requirement:a", "check#requirement:b"),
                CaseClass.SEVERAL,
                Optional.of(EdgeCases.OWES),
                Optional.empty(),
                new Origin(Optional.empty(), Optional.empty(), true)));
  }

  @Test
  void edgeOfAnotherKindDraftsNoCase() {
    assertThat(
            new EdgeCases(Set.of(EdgeKind.GOVERNS))
                .draft(
                    new TestEdgeTreeBuilder()
                        .edge(
                            "d#decision:use-a-store",
                            EdgeKind.LINKS,
                            "check#requirement:a",
                            Map.of())
                        .tree()))
        .isEmpty();
  }

  @Test
  void removedRequirementIsNotGold() {
    assertThat(
            new EdgeCases(Set.of(EdgeKind.GOVERNS))
                .draft(
                    new TestEdgeTreeBuilder()
                        .edge(
                            "d#decision:use-a-store",
                            EdgeKind.GOVERNS,
                            "check#requirement:a",
                            Map.of(Edge.REMOVES, "true"))
                        .tree()))
        .isEmpty();
  }

  @Test
  void decisionTitleNamingItsGoldRequirementIsDraftedWithoutThatTitle() {
    List<Case> cases =
        new EdgeCases(Set.of(EdgeKind.GOVERNS))
            .draft(
                new TestEdgeTreeBuilder()
                    .node("d#decision:keep-b", NodeKind.DECISION, "Keep Beta rule in a store")
                    .edge("d#decision:keep-b", EdgeKind.GOVERNS, "check#requirement:b", Map.of())
                    .tree());

    assertThat(cases).extracting(Case::task).containsExactly("Keep in a store");
  }
}
