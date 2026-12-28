package dev.hodos.nav.ablate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.nav.CaseException;
import java.util.List;
import org.junit.jupiter.api.Test;

class RecommendationAblationTest {

  @Test
  void flattenIndexLinksThePageOfEachDeepRequirementOnceFromTheEntryPage() {
    Recommendation flatten =
        new Recommendation(
            "flatten-index",
            List.of("index.md", "a#sign-in", "a#sign-out"),
            "",
            List.of(),
            new Evidence(false, ""));

    MutatedTree applied =
        RecommendationAblation.apply(new TestTreeBuilder().tree(), flatten, new FakeMutator());

    assertThat(applied.text("index.md"))
        .hasValue(
            "# Index\n\n[Sign in](specs/a.md)\n[Terms](glossary.md)\n[specs/a.md](specs/a.md)\n");
    assertThat(applied.graph().edges())
        .contains(
            new Edge(
                new CanonicalId("index.md"),
                EdgeKind.LINKS,
                new CanonicalId("specs/a.md"),
                new Span("index.md", 5, 5),
                "specs/a.md",
                "specs/a.md"));
    assertThat(applied.injected()).isEqualTo(1);
  }

  @Test
  void flattenIndexLinksFromEntryPageInFolderRelativeToThatFolder() {
    Recommendation flatten =
        new Recommendation(
            "flatten-index",
            List.of("docs/index.md", "a#sign-in"),
            "",
            List.of(),
            new Evidence(false, ""));

    MutatedTree applied =
        RecommendationAblation.apply(new TestTreeBuilder().tree(), flatten, new FakeMutator());

    assertThat(applied.text("docs/index.md")).hasValue("[specs/a.md](../specs/a.md)\n");
  }

  @Test
  void kindWithNoAblationIsRefusedNamingTheKindsThatHaveOne() {
    Recommendation qualify =
        new Recommendation(
            "qualify-reference", List.of("billing"), "", List.of(), new Evidence(false, ""));

    assertThatThrownBy(() ->
            RecommendationAblation.apply(new TestTreeBuilder().tree(), qualify, new FakeMutator()))
        .isInstanceOf(CaseException.class)
        .hasMessage(
            "no ablation for recommendation kind `qualify-reference`; one of: flatten-index");
  }
}
