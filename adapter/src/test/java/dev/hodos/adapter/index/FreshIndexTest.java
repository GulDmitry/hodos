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
import java.util.stream.Stream;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.Size;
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
        new FreshIndex(new IndexFolder(root), new IndexCompiler(new Summary(200)), "abc-25");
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

  @Test
  void whenOnePagesProseChangesThenOneSegmentIsCompiledAndTheFolderEqualsFullRebuild() {
    TestSpecPagesBuilder pages =
        new TestSpecPagesBuilder(root)
            .page(
                "specs/check/spec.md",
                """
                # check Specification

                ## Requirements

                ### Requirement: Gates
                A gate SHALL read.
                """)
            .page("specs/links/spec.md", "# links Specification\n");
    DirectoryTree first = new DirectoryTree(root, new Profiles().reader("openspec", root));
    IndexCompiler compiler = new IndexCompiler(new Summary(200));
    FreshIndex index =
        new FreshIndex(
            new IndexFolder(root), new PagedIndex(compiler, new SegmentsFolder(root)), "abc-25");
    index.index(first, first.sources(), "openspec@1", "files: []", false);
    pages.page(
        "specs/check/spec.md",
        """
        # check Specification

        ## Requirements

        ### Requirement: Gates
        A gate SHALL stop.
        """);
    DirectoryTree next = new DirectoryTree(root, new Profiles().reader("openspec", root));
    FakeCountingPagedTree counted = new FakeCountingPagedTree(next);

    Index answered = index.index(counted, next.sources(), "openspec@1", "files: []", false);

    assertThat(counted.compiled()).containsExactly("specs/check/spec.md");
    assertThat(answered).isEqualTo(compiler.compile(next, answered.meta()));
  }

  @Test
  void whenOnePageRenamesWhatTheOtherMentionsThenBothAreCompiledAndTheFolderEqualsFullRebuild() {
    TestSpecPagesBuilder pages =
        new TestSpecPagesBuilder(root)
            .page(
                "specs/check/spec.md",
                """
                # check Specification

                ## Requirements

                ### Requirement: Gates
                A gate SHALL read.
                """)
            .page("specs/links/spec.md", "# links Specification\n")
            .page("changes/c1/proposal.md", "# abc-42: gates\n\n## Why\n\nNeed.\n")
            .page(
                "changes/c1/specs/check/spec.md",
                "## MODIFIED Requirements\n\n### Requirement: Gates\nA gate SHALL read more.\n");
    DirectoryTree first = new DirectoryTree(root, new Profiles().reader("openspec", root));
    IndexCompiler compiler = new IndexCompiler(new Summary(200));
    FreshIndex index =
        new FreshIndex(
            new IndexFolder(root), new PagedIndex(compiler, new SegmentsFolder(root)), "abc-25");
    index.index(first, first.sources(), "openspec@1", "files: []", false);
    pages.page(
        "specs/check/spec.md",
        """
        # check Specification

        ## Requirements

        ### Requirement: Checks
        A gate SHALL read.
        """);
    DirectoryTree next = new DirectoryTree(root, new Profiles().reader("openspec", root));
    FakeCountingPagedTree counted = new FakeCountingPagedTree(next);

    Index answered = index.index(counted, next.sources(), "openspec@1", "files: []", false);

    assertThat(counted.compiled())
        .containsExactly("changes/c1/specs/check/spec.md", "specs/check/spec.md");
    assertThat(answered).isEqualTo(compiler.compile(next, answered.meta()));
  }

  @Test
  void whenOnePageIsDeletedThenItsSegmentGoesAndTheFolderEqualsFullRebuild() throws IOException {
    TestSpecPagesBuilder pages =
        new TestSpecPagesBuilder(root)
            .page("specs/check/spec.md", "# check Specification\n")
            .page("specs/links/spec.md", "# links Specification\n");
    DirectoryTree first = new DirectoryTree(root, new Profiles().reader("openspec", root));
    IndexCompiler compiler = new IndexCompiler(new Summary(200));
    FreshIndex index =
        new FreshIndex(
            new IndexFolder(root), new PagedIndex(compiler, new SegmentsFolder(root)), "abc-25");
    index.index(first, first.sources(), "openspec@1", "files: []", false);
    pages.remove("specs/links/spec.md");
    DirectoryTree next = new DirectoryTree(root, new Profiles().reader("openspec", root));
    FakeCountingPagedTree counted = new FakeCountingPagedTree(next);

    Index answered = index.index(counted, next.sources(), "openspec@1", "files: []", false);

    assertThat(counted.compiled()).isEmpty();
    try (Stream<Path> kept = Files.list(root.resolve(".hodos/cache/index/segments"))) {
      assertThat(kept.filter(file -> file.toString().endsWith(".json"))).hasSize(1);
    }
    assertThat(answered).isEqualTo(compiler.compile(next, answered.meta()));
  }

  @Property(tries = 15)
  boolean whenAnySequenceOfEditsIsIndexedStepByStepThenTheFolderEqualsFullRebuild(
      @ForAll @Size(max = 6) List<@IntRange(min = 0, max = 11) Integer> edits) {
    List<String> paths =
        List.of(
            "specs/check/spec.md",
            "specs/links/spec.md",
            "changes/c1/specs/check/spec.md",
            "changes/c1/proposal.md");
    List<List<String>> texts =
        List.of(
            List.of(
                """
                # check Specification

                ## Requirements

                ### Requirement: Gates
                A gate SHALL read.
                """,
                """
                # check Specification

                ## Requirements

                ### Requirement: Checks
                A gate SHALL run.
                """),
            List.of(
                "# links Specification\n",
                "# links Specification\n\nSee [check](../check/spec.md).\n"),
            List.of(
                "## MODIFIED Requirements\n\n### Requirement: Gates\nA gate SHALL read more.\n",
                "## ADDED Requirements\n\n### Requirement: Checks\nA check SHALL run.\n"),
            List.of(
                "# abc-42: gates\n\n## Why\n\nNeed.\n", "# abc-42: checks\n\n## Why\n\nLate.\n"));
    IndexCompiler compiler = new IndexCompiler(new Summary(200));
    try (TestSpecPagesBuilder pages = TestSpecPagesBuilder.temporary()) {
      FreshIndex index =
          new FreshIndex(
              new IndexFolder(pages.root()),
              new PagedIndex(compiler, new SegmentsFolder(pages.root())),
              "abc-25");
      for (int edit : edits) {
        String path = paths.get(edit / 3);
        if (edit % 3 == 2) {
          pages.remove(path);
        } else {
          pages.page(path, texts.get(edit / 3).get(edit % 3));
        }
        DirectoryTree tree =
            new DirectoryTree(pages.root(), new Profiles().reader("openspec", pages.root()));
        Index answered = index.index(tree, tree.sources(), "openspec@1", "files: []", false);
        if (!answered.equals(compiler.compile(tree, answered.meta()))) {
          return false;
        }
      }
      return true;
    }
  }

  @Test
  void whenNoSourceChangedThenTheStoredIndexIsServedAndNoSourceIsOpened() {
    new TestSpecPagesBuilder(root)
        .page("specs/check/spec.md", "# check Specification\n")
        .modified("specs/check/spec.md", Instant.now().minusSeconds(3600));
    FreshIndex index =
        new FreshIndex(
            new IndexFolder(root),
            new PagedIndex(new IndexCompiler(new Summary(200)), new SegmentsFolder(root)),
            "abc-25");
    SourceStamps stamps = new SourceStamps(root, true);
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
            new IndexFolder(root), new PagedIndex(compiler, new SegmentsFolder(root)), "abc-25");
    IndexMeta now = IndexMeta.of("abc-25", "openspec@1", "files: []", tree.sources());
    index.reads(tree, now, false);
    FakeCountingPagedTree counted = new FakeCountingPagedTree(tree);

    IndexReads served = index.reads(counted, now, false);

    assertThat(counted.compiled()).isEmpty();
    assertThat(served.stats().hash()).isEqualTo(now.hash());
  }

  @Test
  void whenOnePagesProseChangesThenTheFolderWrittenPageByPageEqualsAFullCompile() {
    TestSpecPagesBuilder pages =
        new TestSpecPagesBuilder(root)
            .page(
                "specs/check/spec.md",
                """
                # check Specification

                ## Requirements

                ### Requirement: Gates
                A gate SHALL read.
                """)
            .page("specs/links/spec.md", "# links Specification\n");
    DirectoryTree first = new DirectoryTree(root, new Profiles().reader("openspec", root));
    IndexCompiler compiler = new IndexCompiler(new Summary(200));
    IndexFolder folder = new IndexFolder(root);
    FreshIndex index =
        new FreshIndex(folder, new PagedIndex(compiler, new SegmentsFolder(root)), "abc-25");
    index.reads(first, IndexMeta.of("abc-25", "openspec@1", "files: []", first.sources()), false);
    pages.page(
        "specs/check/spec.md",
        """
        # check Specification

        ## Requirements

        ### Requirement: Gates
        A gate SHALL stop.
        """);
    DirectoryTree next = new DirectoryTree(root, new Profiles().reader("openspec", root));
    IndexMeta now = IndexMeta.of("abc-25", "openspec@1", "files: []", next.sources());

    index.reads(new FakeCountingPagedTree(next), now, false);

    assertThat(folder.read()).contains(compiler.compile(next, now));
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
    IndexFolder folder = new IndexFolder(root);
    IndexMeta now = IndexMeta.of("abc-25", "openspec@1", "files: []", tree.sources());

    new FreshIndex(folder, compiler, "abc-25").reads(tree, now, false);

    assertThat(folder.read()).contains(compiler.compile(tree, now));
  }
}
