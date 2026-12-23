package dev.hodos.adapter.filesystem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.markdown.MarkdownReader;
import dev.hodos.core.model.Document;
import dev.hodos.core.model.Link;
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

    assertThat(tree.documents())
        .extracting(Document::path)
        .containsExactly("README.md", "specs/check/spec.md");
    assertThat(tree.documents().getLast().links()).containsExactly(new Link("../README.md", 2));
    assertThat(tree.documents().getLast().anchors()).containsExactly("purpose");
  }

  @Test
  void aHiddenDirectoryOrFileIsNotRead() throws IOException {
    Files.createDirectories(root.resolve(".git/hooks"));
    Files.writeString(root.resolve(".git/hooks/README.md"), "[gone](missing.md)\n");
    Files.writeString(root.resolve(".draft.md"), "[gone](missing.md)\n");

    DirectoryTree tree = new DirectoryTree(root, new MarkdownReader());

    assertThat(tree.documents()).isEmpty();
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

    assertThatThrownBy(tree::documents).isInstanceOf(UncheckedIOException.class);
  }
}
