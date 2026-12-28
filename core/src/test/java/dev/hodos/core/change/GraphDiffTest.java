package dev.hodos.core.change;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class GraphDiffTest {

  private final GraphDiff diff = new GraphDiff(NodeKind.REQUIREMENT);

  @Test
  void aRequirementOnlyInTheLaterRevisionIsAdded() {
    SpecTree before = new TestRevisionBuilder().page("s.md", "A\n").tree();
    SpecTree after =
        new TestRevisionBuilder().page("s.md", "A\n").requirement("s#pay", "s.md", 1, 1).tree();

    assertThat(diff.compare(before, after))
        .containsExactly(new Change(Change.Kind.ADDED, new CanonicalId("s#pay")));
  }

  @Test
  void aRequirementOnlyInTheEarlierRevisionIsRemoved() {
    SpecTree before =
        new TestRevisionBuilder().page("s.md", "A\n").requirement("s#pay", "s.md", 1, 1).tree();
    SpecTree after = new TestRevisionBuilder().page("s.md", "A\n").tree();

    assertThat(diff.compare(before, after))
        .containsExactly(new Change(Change.Kind.REMOVED, new CanonicalId("s#pay")));
  }

  @Test
  void aRewordedRequirementIsChangedAndAnUntouchedOneIsNotListed() {
    SpecTree before =
        new TestRevisionBuilder()
            .page("s.md", "A user SHALL pay.\nA user SHALL log in.\n")
            .requirement("s#pay", "s.md", 1, 1)
            .requirement("s#login", "s.md", 2, 2)
            .tree();
    SpecTree after =
        new TestRevisionBuilder()
            .page("s.md", "A user SHALL pay at once.\nA user SHALL log in.\n")
            .requirement("s#pay", "s.md", 1, 1)
            .requirement("s#login", "s.md", 2, 2)
            .tree();

    assertThat(diff.compare(before, after))
        .containsExactly(new Change(Change.Kind.CHANGED, new CanonicalId("s#pay")));
  }

  @Test
  void aRequirementTheRecordedRenameCarriesIsRenamed() {
    SpecTree before =
        new TestRevisionBuilder().page("s.md", "A\n").requirement("s#pay", "s.md", 1, 1).tree();
    SpecTree after =
        new TestRevisionBuilder()
            .page("s.md", "A\n")
            .requirement("s#settle", "s.md", 1, 1)
            .renamed("s#pay", "s#settle")
            .tree();

    assertThat(diff.compare(before, after))
        .containsExactly(
            new Change(
                Change.Kind.RENAMED,
                new CanonicalId("s#settle"),
                Optional.of(new CanonicalId("s#pay"))));
  }

  @Test
  void aRetitledRequirementWithNoRecordedRenameIsRemovedAndAdded() {
    SpecTree before =
        new TestRevisionBuilder().page("s.md", "A\n").requirement("s#pay", "s.md", 1, 1).tree();
    SpecTree after =
        new TestRevisionBuilder().page("s.md", "A\n").requirement("s#settle", "s.md", 1, 1).tree();

    assertThat(diff.compare(before, after))
        .containsExactly(
            new Change(Change.Kind.REMOVED, new CanonicalId("s#pay")),
            new Change(Change.Kind.ADDED, new CanonicalId("s#settle")));
  }

  @Test
  void aNodeOfAnotherKindIsNotListedWhateverItsRevision() {
    SpecTree before = new TestRevisionBuilder().page("s.md", "A\n").tree();
    SpecTree after =
        new TestRevisionBuilder()
            .page("s.md", "A\n")
            .node("#code:Ledger", NodeKind.CODE_SYMBOL, "s.md")
            .tree();

    assertThat(diff.compare(before, after)).isEmpty();
  }

  @Test
  void aRecordedRenameOntoRequirementTheEarlierRevisionHeldIsNoRename() {
    SpecTree before =
        new TestRevisionBuilder()
            .page("s.md", "A\nB\n")
            .requirement("s#pay", "s.md", 1, 1)
            .requirement("s#settle", "s.md", 2, 2)
            .tree();
    SpecTree after =
        new TestRevisionBuilder()
            .page("s.md", "A\nB\n")
            .requirement("s#pay", "s.md", 1, 1)
            .requirement("s#settle", "s.md", 2, 2)
            .renamed("s#pay", "s#settle")
            .tree();

    assertThat(diff.compare(before, after)).isEmpty();
  }
}
