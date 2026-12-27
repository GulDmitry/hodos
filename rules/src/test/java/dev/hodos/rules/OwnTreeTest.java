package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.profile.Profiles;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class OwnTreeTest {

  private final Path root = Path.of(System.getProperty("hodos.root"));

  @Test
  void ownSpecsThroughOpenspecProfileHoldNoUnmatchedStructure() {
    assertThat(
            new DirectoryTree(root, new Profiles().reader("openspec", root)).graph().diagnostics())
        .filteredOn(diagnostic -> "unmatched-structure".equals(diagnostic.code()))
        .filteredOn(diagnostic -> diagnostic.spans().getFirst().file().startsWith("openspec/"))
        .isEmpty();
  }
}
