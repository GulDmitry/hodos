package dev.hodos.adapter.source;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SourceTest {

  @TempDir private Path root;

  @Test
  void aLocationWithoutSchemeIsServedAsTheFolderItNames() {
    Path served = new Source(new GitSource(root.resolve("cache"))).folder("specs", "main");

    assertThat(served).isEqualTo(Path.of("specs"));
  }

  @Test
  void aGitUrlIsServedFromItsCheckoutAtTheRef() throws Exception {
    TestRepositoryBuilder origin = new TestRepositoryBuilder(root.resolve("origin"));
    String commit = origin.commit("spec.md", "first\n");

    Path served = new Source(new GitSource(root.resolve("cache"))).folder(origin.url(), "main");

    assertThat(served.getFileName()).hasToString(commit);
  }
}
