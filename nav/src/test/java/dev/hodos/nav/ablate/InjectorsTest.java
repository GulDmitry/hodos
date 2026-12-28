package dev.hodos.nav.ablate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.Caps;
import dev.hodos.core.config.TokenCaps;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.index.Dense;
import dev.hodos.core.index.GeneratedSummary;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.Summaries;
import dev.hodos.core.index.Summary;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.port.SpecTree;
import dev.hodos.nav.Corpus;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.DoubleRange;
import net.jqwik.api.constraints.IntRange;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class InjectorsTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = ';',
      value = {
        "broken-link; index.md; # Index~~[Sign in](specs/a.md)~[Terms](glossary.md-gone)",
        "orphan; index.md; # Index~~[Sign in](specs/a.md)~Terms",
        "depth; index.md; # Index~~[Sign in](specs/a.md)~[Terms](via-1.md)",
        "ambiguous-link-text; index.md; # Index~~[Sign in](specs/a.md)~[Sign in](glossary.md)",
        "missing-scenario; specs/a.md; # a~~### Requirement: Sign in~A user SHALL sign in.~~~~"
            + "### Requirement: Sign out~A user SHALL sign out.",
        "two-meaning-term; glossary.md; # Glossary~~| Term | Definition |~|---|---|~"
            + "| Token | A login's lifetime. |~| Token | A login's proof. |"
      })
  void defectClassAtHalfRewritesOneOfItsTwoCandidatesInItsPage(
      String defect, String file, String expected) {
    SpecTree clean = new TestTreeBuilder().tree();

    MutatedTree injected =
        Injectors.named(defect).inject(clean, new Sample(0.5, 1), new FakeMutator());

    assertThat(String.join("~", injected.text(file).orElseThrow().lines().toList()))
        .isEqualTo(expected);
  }

  @Test
  void duplicateTitleAtHalfOfTwoRequirementsGivesOneTheOthersTitle() {
    SpecTree clean = new TestTreeBuilder().tree();

    MutatedTree injected =
        Injectors.named("duplicate-title").inject(clean, new Sample(0.5, 1), new FakeMutator());

    assertThat(injected.graph().nodes())
        .filteredOn(node -> node.kind() == NodeKind.REQUIREMENT)
        .extracting(Node::fields)
        .extracting(fields -> fields.get("title"))
        .containsExactly("Sign out", "Sign out");
  }

  @Test
  void oversizedNodeAppendsFillerToTheLastLineOfOneRequirement() {
    SpecTree clean = new TestTreeBuilder().tree();

    MutatedTree injected =
        Injectors.named("oversized-node").inject(clean, new Sample(0.5, 1), new FakeMutator());

    assertThat(injected.text("specs/a.md").orElseThrow().lines().toList())
        .containsOnlyOnce(
            "- **WHEN** the password holds"
                + " This sentence adds words and no meaning.".repeat(16));
  }

  @Test
  void depthServesTheNewPageLinkingOnToTheOldTarget() {
    SpecTree clean = new TestTreeBuilder().tree();

    MutatedTree injected =
        Injectors.named("depth").inject(clean, new Sample(0.5, 1), new FakeMutator());

    assertThat(injected.holds("via-1.md")).isTrue();
    assertThat(injected.text("via-1.md")).hasValue("# Terms\n\n[Terms](glossary.md)\n");
  }

  @Test
  void linkWhoseLineTheFormatCannotRewriteIsNeverBroken() {
    SpecTree clean = new TestTreeBuilder().unwritten(1, "help.md").tree();

    MutatedTree injected =
        Injectors.named("broken-link").inject(clean, new Sample(1, 1), new FakeMutator());

    assertThat(injected.graph().edges())
        .filteredOn(Edge::resolved)
        .extracting(edge -> edge.to().value())
        .containsExactly("help.md");
  }

  @Test
  void twoMeaningTermGivesOneTermTheOthersName() {
    SpecTree clean = new TestTreeBuilder().tree();

    MutatedTree injected =
        Injectors.named("two-meaning-term").inject(clean, new Sample(0.5, 1), new FakeMutator());

    assertThat(injected.graph().nodes())
        .filteredOn(node -> node.kind() == NodeKind.TERM)
        .extracting(node -> node.id().value())
        .containsExactly("#term:Token", "#term:Token");
  }

  @Test
  void generatedSummaryIsKeptOnTheInjectedIndexWhileItsRequirementIsUntouched() {
    SpecTree clean = new TestTreeBuilder().tree();
    Corpus corpus =
        new Corpus(
            "a",
            new IndexCompiler(new Summary(200))
                .compile(clean, IndexMeta.of("abc-25", "openspec@1", "", new TreeMap<>())),
            clean,
            new Caps(200, 2000, new TokenCaps(2000, 2000, 2000, 2000, 2000), 5, 3, 10),
            Optional.empty(),
            Dense::off);
    Summaries summaries =
        new Summaries(
            List.of(
                GeneratedSummary.of(
                    "a#sign-in",
                    """
                    ### Requirement: Sign in
                    A user SHALL sign in.
                    #### Scenario: Password
                    - **WHEN** the password holds
                    """,
                    "Signing in, generated."),
                GeneratedSummary.of(
                    "a#sign-out",
                    "### Requirement: Sign out\nA user SHALL sign out.\n",
                    "Signing out, generated.")));
    Injection injection = new Injection(Injectors.named("oversized-node"), new FakeMutator(), 1);

    Corpus injected = injection.into(corpus, summaries, 0.5);

    assertThat(injected.index().nodes())
        .extracting(IndexNode::summary)
        .contains("Signing out, generated.")
        .doesNotContain("Signing in, generated.");
  }

  @Test
  void unknownDefectClassFailsNamingEveryClass() {
    assertThatThrownBy(() -> Injectors.named("typo"))
        .isInstanceOf(CaseException.class)
        .hasMessage(
            "no defect class `typo`; one of: broken-link, orphan, depth, ambiguous-link-text,"
                + " duplicate-title, oversized-node, missing-scenario, two-meaning-term,"
                + " vague-word");
  }

  @Property
  boolean sameSeedInjectingTwiceGivesEqualCorpora(
      @ForAll @IntRange(max = 7) int defect,
      @ForAll @DoubleRange(min = 0.01, max = 1) double rate,
      @ForAll long seed) {
    SpecTree clean = new TestTreeBuilder().tree();
    Injector injector = Injectors.all().get(defect);

    return injector
        .inject(clean, new Sample(rate, seed), new FakeMutator())
        .equals(injector.inject(clean, new Sample(rate, seed), new FakeMutator()));
  }
}
