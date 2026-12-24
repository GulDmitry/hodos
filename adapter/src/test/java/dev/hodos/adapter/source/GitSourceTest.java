package dev.hodos.adapter.source;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GitSourceTest {

  @TempDir private Path root;

  @Test
  void aBranchIsServedAtItsResolvedCommit() throws Exception {
    TestRepositoryBuilder origin = new TestRepositoryBuilder(root.resolve("origin"));
    String commit = origin.commit("spec.md", "first\n");

    Path served = new GitSource(root.resolve("cache")).served(origin.url(), "main");

    assertThat(served.getFileName()).hasToString(commit);
    assertThat(served.resolve("spec.md")).hasContent("first");
  }

  @Test
  void aRefreshAfterNewCommitMovesThePointerToIt() throws Exception {
    TestRepositoryBuilder origin = new TestRepositoryBuilder(root.resolve("origin"));
    origin.commit("spec.md", "first\n");
    GitSource source = new GitSource(root.resolve("cache"));
    source.served(origin.url(), "main");
    String second = origin.commit("spec.md", "second\n");

    source.refresh(origin.url(), "main");

    Path served = source.served(origin.url(), "main");
    assertThat(served.getFileName()).hasToString(second);
    assertThat(served.resolve("spec.md")).hasContent("second");
  }

  @Test
  void aPinnedCommitNeverMovesOnRefresh() throws Exception {
    TestRepositoryBuilder origin = new TestRepositoryBuilder(root.resolve("origin"));
    String first = origin.commit("spec.md", "first\n");
    GitSource source = new GitSource(root.resolve("cache"));
    source.served(origin.url(), first);
    origin.commit("spec.md", "second\n");

    Path refreshed = source.refresh(origin.url(), first);

    assertThat(refreshed.resolve("spec.md")).hasContent("first");
  }

  @Test
  void aRefNoCommitCarriesIsRefusedNamingIt() throws Exception {
    TestRepositoryBuilder origin = new TestRepositoryBuilder(root.resolve("origin"));
    origin.commit("spec.md", "first\n");

    assertThatThrownBy(() -> new GitSource(root.resolve("cache")).served(origin.url(), "nowhere"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("nowhere");
  }
}
