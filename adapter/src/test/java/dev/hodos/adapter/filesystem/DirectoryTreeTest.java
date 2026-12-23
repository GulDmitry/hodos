package dev.hodos.adapter.filesystem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.markdown.MarkdownReader;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DirectoryTreeTest {

  @TempDir private Path root;

  @Test
  void everyMarkdownFileIsDocumentNamedByItsPathFromTheRoot() throws IOException {
    Files.createDirectories(root.resolve("specs/check"));
    Files.writeString(root.resolve("specs/check/spec.md"), "# Purpose\n[index](../README.md)\n");
    Files.writeString(root.resolve("README.md"), "# hodos\n");
    Files.writeString(root.resolve("notes.txt"), "[not a page](missing.md)\n");
    Files.createDirectories(root.resolve("folder.md"));

    DirectoryTree tree = new DirectoryTree(root, new MarkdownReader());

    assertThat(tree.graph().nodes())
        .extracting(Node::id, Node::kind)
        .containsExactly(
            tuple(new CanonicalId("README.md"), NodeKind.DOCUMENT),
            tuple(new CanonicalId("README.md#hodos"), NodeKind.SECTION),
            tuple(new CanonicalId("specs/check/spec.md"), NodeKind.DOCUMENT),
            tuple(new CanonicalId("specs/check/spec.md#purpose"), NodeKind.SECTION));
    assertThat(tree.graph().edges())
        .extracting(Edge::from, Edge::to, edge -> edge.span().firstLine())
        .containsExactly(
            tuple(new CanonicalId("specs/check/spec.md"), new CanonicalId("specs/README.md"), 2));
  }

  @Test
  void aHiddenDirectoryOrFileIsNotRead() throws IOException {
    Files.createDirectories(root.resolve(".git/hooks"));
    Files.writeString(root.resolve(".git/hooks/README.md"), "[gone](missing.md)\n");
    Files.writeString(root.resolve(".draft.md"), "[gone](missing.md)\n");

    DirectoryTree tree = new DirectoryTree(root, new MarkdownReader());

    assertThat(tree.graph().nodes()).isEmpty();
  }

  @Test
  void theTreeHoldsFilesAndDirectoriesInsideAndBesideItsRoot() throws IOException {
    Path specs = Files.createDirectories(root.resolve("openspec/specs"));
    Files.writeString(root.resolve("LICENSE"), "");

    DirectoryTree tree = new DirectoryTree(specs, new MarkdownReader());

    assertThat(tree.holds("../../LICENSE")).isTrue();
    assertThat(tree.holds("..")).isTrue();
    assertThat(tree.holds("check/spec.md")).isFalse();
    assertThat(tree.holds("check\0spec.md")).isFalse();
  }

  @Test
  void aRootThatCannotBeReadFailsTheRun() {
    DirectoryTree tree = new DirectoryTree(root.resolve("missing"), new MarkdownReader());

    assertThatThrownBy(tree::graph).isInstanceOf(UncheckedIOException.class);
  }
}
