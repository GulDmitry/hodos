package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class QualifyReferenceRecommenderTest {

  @Test
  void bareSectionNumberTwoFoldersDeclareMentionedFortyTimesIsAdvisedItsQualifiedForm() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .document("decisions/d1.md", 50)
            .node("billing/spec.md", "§7", NodeKind.SECTION, 2, 3)
            .node("shipping/spec.md", "§7", NodeKind.SECTION, 2, 3);
    IntStream.rangeClosed(1, 40)
        .forEach(line ->
            graph.written("decisions/d1.md", line, EdgeKind.MENTIONS, "billing/spec.md#§7", "§7"));

    List<Recommendation> advised =
        new QualifyReferenceRecommender()
            .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of());

    assertThat(advised)
        .extracting(Recommendation::kind, Recommendation::targets, Recommendation::change)
        .containsExactly(
            tuple(
                "qualify-reference",
                List.of("decisions/d1.md", "billing/spec.md#§7"),
                "write the 40 mentions of `§7` in `decisions/d1.md` as `billing §7`:"
                    + " `shipping/spec.md` declares `§7` too"));
  }

  @Test
  void sectionNumberTwoFilesOfOneFolderDeclareIsAdvisedTheFormNamingTheFile() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .document("decisions/d1.md", 5)
            .node("billing/spec.md", "§7", NodeKind.SECTION, 2, 3)
            .node("billing/rules.md", "§7", NodeKind.SECTION, 2, 3)
            .written("decisions/d1.md", 2, EdgeKind.MENTIONS, "billing/spec.md#§7", "§7");

    assertThat(
            new QualifyReferenceRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .extracting(Recommendation::change)
        .containsExactly(
            "write the 1 mentions of `§7` in `decisions/d1.md` as `billing/spec §7`:"
                + " `billing/rules.md` declares `§7` too");
  }

  @Test
  void shortIdOnlyOneScopeDeclaresIsNotAdvisedToBeQualified() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .document("decisions/d1.md", 5)
            .node("billing/spec.md", "§7", NodeKind.SECTION, 2, 3)
            .written("decisions/d1.md", 2, EdgeKind.MENTIONS, "billing/spec.md#§7", "§7");

    assertThat(
            new QualifyReferenceRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .isEmpty();
  }
}
