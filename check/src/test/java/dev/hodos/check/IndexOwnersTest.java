package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import org.junit.jupiter.api.Test;

class IndexOwnersTest {

  private final Node capability =
      new Node(
          new CanonicalId("a/x/spec.md#capability:x"),
          NodeKind.CAPABILITY,
          "spec",
          new Span("a/x/spec.md", 1, 5));

  @Test
  void whenOneIndexPageIsConfiguredThenItCoversEveryCapability() {
    assertThat(IndexOwners.covers(List.of("b/README.md"), "b/README.md", capability)).isTrue();
  }

  @Test
  void whenCapabilityLiesUnderOnePageFolderThenOnlyThatPageCoversIt() {
    List<String> pages = List.of("a/README.md", "b/README.md");

    assertThat(IndexOwners.covers(pages, "a/README.md", capability)).isTrue();
    assertThat(IndexOwners.covers(pages, "b/README.md", capability)).isFalse();
  }

  @Test
  void whenNoPageFolderHoldsTheCapabilityThenEveryPageCoversIt() {
    List<String> pages = List.of("c/README.md", "b/README.md");

    assertThat(IndexOwners.covers(pages, "b/README.md", capability)).isTrue();
    assertThat(IndexOwners.covers(pages, "c/README.md", capability)).isTrue();
  }

  @Test
  void whenAPageSitsAtTheRootThenItOwnsEveryCapabilityBesideTheFolderPages() {
    List<String> pages = List.of("README.md", "b/README.md");

    assertThat(IndexOwners.covers(pages, "README.md", capability)).isTrue();
    assertThat(IndexOwners.covers(pages, "b/README.md", capability)).isFalse();
  }

  @Test
  void whenPagesNestThenTheDeeperFolderIsNotTheOwnerOfAShallowerCapability() {
    List<String> pages = List.of("a/b/README.md", "a/README.md");

    assertThat(IndexOwners.covers(pages, "a/README.md", capability)).isTrue();
    assertThat(IndexOwners.covers(pages, "a/b/README.md", capability)).isFalse();
  }
}
