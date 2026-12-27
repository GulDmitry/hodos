package dev.hodos.adapter.filesystem;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.tree.Comment;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class KeptTreeTest {

  @TempDir private Path root;

  @Test
  void everyGateOfOneRunReadsTheGraphAndPageTreeBuiltAtTheFirstAsk() throws IOException {
    Files.writeString(root.resolve("README.md"), "# One\n");
    KeptTree tree = new KeptTree(new DirectoryTree(root, new Profiles().reader("openspec", root)));

    assertThat(tree.graph()).isSameAs(tree.graph());
    assertThat(tree.document("README.md").orElseThrow())
        .isSameAs(tree.document("README.md").orElseThrow());
  }

  @Test
  void pageEditedAfterTheRunReadItIsReadByEveryLaterGateAsItWasThen() throws IOException {
    Files.writeString(root.resolve("README.md"), "# One\n");
    KeptTree tree = new KeptTree(new DirectoryTree(root, new Profiles().reader("openspec", root)));
    tree.text("README.md");

    Files.writeString(root.resolve("README.md"), "# Two\n");

    assertThat(tree.text("README.md")).contains("# One\n");
    assertThat(tree.graph().nodes())
        .extracting(Node::id)
        .containsExactly(new CanonicalId("README.md"), new CanonicalId("README.md#one"));
  }

  @Test
  void keptTreeHoldsThePagesAndKindsOfTheTreeItReads() throws IOException {
    Files.writeString(root.resolve("README.md"), "# One\n");
    DirectoryTree read = new DirectoryTree(root, new Profiles().reader("openspec", root));
    KeptTree tree = new KeptTree(read);

    assertThat(tree.holds("README.md")).isTrue();
    assertThat(tree.holds("gone.md")).isFalse();
    assertThat(tree.kinds()).isEqualTo(read.kinds()).isNotEmpty();
  }

  @Test
  void commentsOfMarkdownPageAreItsHtmlCommentsAndOtherPathsHoldNone() throws IOException {
    Files.writeString(root.resolve("README.md"), "# One\n\n<!-- note for the owner -->\n");
    Files.writeString(root.resolve("notes.txt"), "<!-- not a page -->\n");
    KeptTree tree = new KeptTree(new DirectoryTree(root, new Profiles().reader("openspec", root)));

    assertThat(tree.comments("README.md"))
        .extracting(Comment::text)
        .containsExactly("note for the owner");
    assertThat(tree.comments("notes.txt")).isEmpty();
    assertThat(tree.comments("gone.md")).isEmpty();
  }
}
