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

class DeclareLocalScopeRecommenderTest {

  @Test
  void thirtyFilesDeclaringTheSameLocalIdsNeverMentionedAcrossAreAdvisedPrivatePrefix() {
    TestGraphBuilder graph = new TestGraphBuilder();
    IntStream.rangeClosed(10, 39)
        .forEach(
            change -> graph.numbered("changes/c" + change + ".md", "T", NodeKind.SECTION, 5, 2));
    graph.written("changes/c10.md", 3, EdgeKind.MENTIONS, "changes/c10.md#T1", "T1");

    List<Recommendation> advised =
        new DeclareLocalScopeRecommender()
            .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of());

    assertThat(advised)
        .extracting(
            Recommendation::kind,
            recommendation -> recommendation.targets().size(),
            Recommendation::change)
        .containsExactly(
            tuple(
                "declare-local-scope",
                30,
                "declare `T` private to its file: 30 files each declare their own `T` ids and"
                    + " none mentions another's"));
  }

  @Test
  void localIdsOneFileMentionsInAnotherAreNotAdvisedPrivatePrefix() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .numbered("changes/a.md", "T", NodeKind.SECTION, 2, 2)
            .numbered("changes/b.md", "T", NodeKind.SECTION, 2, 2)
            .written("changes/b.md", 3, EdgeKind.MENTIONS, "changes/a.md#T1", "T1");

    assertThat(
            new DeclareLocalScopeRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .isEmpty();
  }

  @Test
  void idsTheProfileAlreadyDeclaresPrivateToTheirFileAreNotAdvisedPrivatePrefix() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .node("billing/deltas/refund.md", "local:T1", NodeKind.TEST, 4, 4)
            .node("shipping/deltas/parcel.md", "local:T1", NodeKind.TEST, 4, 4);

    assertThat(
            new DeclareLocalScopeRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .isEmpty();
  }

  @Test
  void prefixWhoseFilesDeclareDistinctIdsIsNotAdvisedPrivate() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .node("changes/a.md", "T1", NodeKind.SECTION, 2, 3)
            .node("changes/a.md", "overview", NodeKind.SECTION, 4, 5)
            .node("changes/b.md", "T2", NodeKind.SECTION, 2, 3);

    assertThat(
            new DeclareLocalScopeRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .isEmpty();
  }

  @Test
  void idsOneFileMentionsInAnotherOnlyThroughAnUnresolvedMentionAreAdvisedPrivatePrefix() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .numbered("changes/a.md", "T", NodeKind.SECTION, 2, 2)
            .numbered("changes/b.md", "T", NodeKind.SECTION, 2, 2)
            .edge("changes/b.md", EdgeKind.MENTIONS, "changes/a.md#T1", false);

    assertThat(
            new DeclareLocalScopeRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .extracting(Recommendation::kind)
        .containsExactly("declare-local-scope");
  }
}
