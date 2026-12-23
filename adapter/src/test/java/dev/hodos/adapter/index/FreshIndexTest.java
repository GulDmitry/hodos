package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.Summary;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FreshIndexTest {

  @TempDir private Path root;

  @Test
  void specChangedAfterTheIndexWasWrittenIsAnsweredFromRebuiltIndex() throws IOException {
    Path spec = root.resolve("openspec/specs/check/spec.md");
    Files.createDirectories(spec.getParent());
    Files.writeString(
        spec,
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));
    FreshIndex index = new FreshIndex(new IndexFile(root), new IndexCompiler(new Summary(200)));
    index.index(tree, "openspec@development", false);
    Files.writeString(
        spec,
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL stop.\n");

    Index answered = index.index(tree, "openspec@development", false);

    assertThat(answered.nodes())
        .extracting(IndexNode::summary)
        .containsExactly("", "check: A gate SHALL stop.", "");
    assertThat(new IndexFile(root).read()).contains(answered);
  }

  @ParameterizedTest
  @CsvSource({"openspec@1, false, true", "openspec@2, false, false", "openspec@1, true, false"})
  void storedIndexIsAnsweredOnlyWhileItsMetaMatchesAndNoRebuildIsAsked(
      String profile, boolean rebuild, boolean fromStore) throws IOException {
    Path spec = root.resolve("openspec/specs/check/spec.md");
    Files.createDirectories(spec.getParent());
    Files.writeString(spec, "# check Specification\n");
    DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));
    IndexFile file = new IndexFile(root);
    FreshIndex index = new FreshIndex(file, new IndexCompiler(new Summary(200)));
    file.write(new Index(List.of(), List.of(), index.index(tree, "openspec@1", false).meta()));

    Index answered = index.index(tree, profile, rebuild);

    assertThat(answered.nodes().isEmpty()).isEqualTo(fromStore);
  }
}
