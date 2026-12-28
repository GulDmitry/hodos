package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.filesystem.TestSpecPagesBuilder;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.IndexReads;
import dev.hodos.core.index.Postings;
import dev.hodos.core.index.Summary;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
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
        """
        # check Specification

        ## Requirements

        ### Requirement: Gates
        A gate SHALL read.
        """);
    DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));
    FreshIndex index =
        new FreshIndex(
            new IndexFolder(root.resolve(".hodos")), new IndexCompiler(new Summary(200)), "abc-25");
    index.index(tree, tree.sources(), "openspec@development", "profile: openspec\n", false);
    Files.writeString(
        spec,
        """
        # check Specification

        ## Requirements

        ### Requirement: Gates
        A gate SHALL stop.
        """);

    DirectoryTree next = new DirectoryTree(root, new Profiles().reader("openspec", root));

    Index answered =
        index.index(next, next.sources(), "openspec@development", "profile: openspec\n", false);

    assertThat(answered.nodes())
        .extracting(IndexNode::summary)
        .containsExactly("", "check: A gate SHALL stop.", "");
    assertThat(new IndexFolder(root.resolve(".hodos")).read()).contains(answered);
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
    IndexFolder file = new IndexFolder(root.resolve(".hodos"));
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
    IndexFolder file = new IndexFolder(root.resolve(".hodos"));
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

  @Test
  void whenNoSourceChangedThenTheStoredIndexIsServedAndNoSourceIsOpened() {
    new TestSpecPagesBuilder(root)
        .page("specs/check/spec.md", "# check Specification\n")
        .modified("specs/check/spec.md", Instant.now().minusSeconds(3600));
    FreshIndex index =
        new FreshIndex(
            new IndexFolder(root.resolve(".hodos")),
            new PagedIndex(
                new IndexCompiler(new Summary(200)), new SegmentsFolder(root.resolve(".hodos"))),
            "abc-25");
    SourceStamps stamps = new SourceStamps(root, root.resolve(".hodos"), true);
    DirectoryTree first = new DirectoryTree(root, new Profiles().reader("openspec", root));
    Index built = index.index(first, stamps, "openspec@1", "files: []", false);
    new TestSpecPagesBuilder(root).unreadable("specs/check/spec.md");
    DirectoryTree next = new DirectoryTree(root, new Profiles().reader("openspec", root));

    Index answered = index.index(next, stamps, "openspec@1", "files: []", false);

    assertThat(answered).isEqualTo(built);
  }

  @Test
  void whenTheStoredFolderHoldsTheSameSourcesThenItsReadsAreServedAndNoPageIsCompiled() {
    new TestSpecPagesBuilder(root)
        .page(
            "specs/check/spec.md",
            """
            # check Specification

            ## Requirements

            ### Requirement: Gates
            A gate SHALL read.
            """);
    DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));
    IndexCompiler compiler = new IndexCompiler(new Summary(200));
    FreshIndex index =
        new FreshIndex(
            new IndexFolder(root.resolve(".hodos")),
            new PagedIndex(compiler, new SegmentsFolder(root.resolve(".hodos"))),
            "abc-25");
    IndexMeta now = IndexMeta.of("abc-25", "openspec@1", "files: []", tree.sources());
    FakeCountingPagedTree built = new FakeCountingPagedTree(tree);
    index.reads(built, now, false);
    FakeCountingPagedTree counted = new FakeCountingPagedTree(tree);

    IndexReads served = index.reads(counted, now, false);

    assertThat(built.compiled()).containsExactly("specs/check/spec.md");
    assertThat(counted.compiled()).isEmpty();
    assertThat(served.stats().hash()).isEqualTo(now.hash());
  }

  @Test
  void whenTheTreeIsNoPagedTreeThenTheFolderIsTheWholeCompile() {
    new TestSpecPagesBuilder(root)
        .page(
            "specs/check/spec.md",
            """
            # check Specification

            ## Requirements

            ### Requirement: Gates
            A gate SHALL read.
            """);
    DirectoryTree tree = new DirectoryTree(root, new Profiles().reader("openspec", root));
    IndexCompiler compiler = new IndexCompiler(new Summary(200));
    IndexFolder folder = new IndexFolder(root.resolve(".hodos"));
    IndexMeta now = IndexMeta.of("abc-25", "openspec@1", "files: []", tree.sources());

    new FreshIndex(folder, compiler, "abc-25").reads(tree, now, false);

    assertThat(folder.read()).contains(compiler.compile(tree, now));
  }
}
