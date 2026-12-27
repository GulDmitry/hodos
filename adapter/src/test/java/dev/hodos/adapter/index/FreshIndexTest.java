package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.Postings;
import dev.hodos.core.index.Summary;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.TreeMap;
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
    FreshIndex index =
        new FreshIndex(new IndexFolder(root), new IndexCompiler(new Summary(200)), "abc-25");
    index.index(tree, tree.sources(), "openspec@development", "profile: openspec\n", false);
    Files.writeString(
        spec,
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL stop.\n");

    DirectoryTree next = new DirectoryTree(root, new Profiles().reader("openspec", root));

    Index answered =
        index.index(next, next.sources(), "openspec@development", "profile: openspec\n", false);

    assertThat(answered.nodes())
        .extracting(IndexNode::summary)
        .containsExactly("", "check: A gate SHALL stop.", "");
    assertThat(new IndexFolder(root).read()).contains(answered);
  }

  @ParameterizedTest
  @CsvSource({
    "openspec@1, files: [], false, true",
    "openspec@2, files: [], false, false",
    "openspec@1, files: [a], false, false",
    "openspec@1, files: [], true, false"
  })
  void storedIndexIsAnsweredOnlyWhileItsMetaMatchesAndNoRebuildIsAsked(
      String profile, String text, boolean rebuild, boolean fromStore) throws IOException {
    Path spec = root.resolve("openspec/specs/check/spec.md");
    Files.createDirectories(spec.getParent());
    Files.writeString(spec, "# check Specification\n");
    DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));
    IndexFolder file = new IndexFolder(root);
    FreshIndex index = new FreshIndex(file, new IndexCompiler(new Summary(200)), "abc-25");
    file.write(
        new Index(
            List.of(),
            List.of(),
            List.of(),
            new Postings(new TreeMap<>(), new TreeMap<>()),
            List.of(),
            index.index(tree, tree.sources(), "openspec@1", "files: []", false).meta()));

    Index answered = index.index(tree, tree.sources(), profile, text, rebuild);

    assertThat(answered.nodes().isEmpty()).isEqualTo(fromStore);
  }

  @Test
  void anIndexWrittenByAnotherBuildIsRebuilt() throws IOException {
    Path spec = root.resolve("openspec/specs/check/spec.md");
    Files.createDirectories(spec.getParent());
    Files.writeString(spec, "# check Specification\n");
    DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));
    IndexFolder file = new IndexFolder(root);
    file.write(
        new Index(
            List.of(),
            List.of(),
            List.of(),
            new Postings(new TreeMap<>(), new TreeMap<>()),
            List.of(),
            IndexMeta.of("abc-25", "openspec@1", "files: []", tree.sources())));
    FreshIndex index = new FreshIndex(file, new IndexCompiler(new Summary(200)), "abd-25");

    Index answered = index.index(tree, tree.sources(), "openspec@1", "files: []", false);

    assertThat(answered.nodes()).isNotEmpty();
    assertThat(answered.meta().tool()).isEqualTo("abd-25");
  }
}
