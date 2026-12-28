package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.filesystem.TestSpecPagesBuilder;
import dev.hodos.adapter.fuzz.TestFuzzFolderBuilder;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.Summary;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.Size;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PagedIndexTest {

  @TempDir private Path root;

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
    TestFreshIndexBuilder fresh = new TestFreshIndexBuilder(root);
    FreshIndex index = fresh.indexed();
    pages.page(
        "specs/check/spec.md",
        """
        # check Specification

        ## Requirements

        ### Requirement: Gates
        A gate SHALL stop.
        """);
    DirectoryTree next = fresh.tree();
    FakeCountingPagedTree counted = new FakeCountingPagedTree(next);

    Index answered = index.index(counted, next.sources(), "openspec@1", "files: []", false);

    assertThat(counted.compiled()).containsExactly("specs/check/spec.md");
    assertThat(answered).isEqualTo(fresh.compiler().compile(next, answered.meta()));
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
    TestFreshIndexBuilder fresh = new TestFreshIndexBuilder(root);
    FreshIndex index = fresh.indexed();
    pages.page(
        "specs/check/spec.md",
        """
        # check Specification

        ## Requirements

        ### Requirement: Checks
        A gate SHALL read.
        """);
    DirectoryTree next = fresh.tree();
    FakeCountingPagedTree counted = new FakeCountingPagedTree(next);

    Index answered = index.index(counted, next.sources(), "openspec@1", "files: []", false);

    assertThat(counted.compiled())
        .containsExactly("changes/c1/specs/check/spec.md", "specs/check/spec.md");
    assertThat(answered).isEqualTo(fresh.compiler().compile(next, answered.meta()));
  }

  @Test
  void whenOnePageIsDeletedThenItsSegmentGoesAndTheFolderEqualsFullRebuild() throws IOException {
    TestSpecPagesBuilder pages =
        new TestSpecPagesBuilder(root)
            .page("specs/check/spec.md", "# check Specification\n")
            .page("specs/links/spec.md", "# links Specification\n");
    TestFreshIndexBuilder fresh = new TestFreshIndexBuilder(root);
    FreshIndex index = fresh.indexed();
    pages.remove("specs/links/spec.md");
    DirectoryTree next = fresh.tree();
    FakeCountingPagedTree counted = new FakeCountingPagedTree(next);

    Index answered = index.index(counted, next.sources(), "openspec@1", "files: []", false);

    assertThat(counted.compiled()).isEmpty();
    try (Stream<Path> kept = Files.list(root.resolve(".hodos/cache/index/segments"))) {
      assertThat(kept.filter(file -> file.toString().endsWith(".json"))).hasSize(1);
    }
    assertThat(answered).isEqualTo(fresh.compiler().compile(next, answered.meta()));
  }

  @Property(tries = 15)
  boolean whenAnySequenceOfEditsIsIndexedStepByStepThenTheFolderEqualsFullRebuild(
      @ForAll @Size(max = 6) List<@IntRange(min = 0, max = 11) Integer> edits) throws IOException {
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
    try (TestFuzzFolderBuilder folder = new TestFuzzFolderBuilder()) {
      TestSpecPagesBuilder pages = new TestSpecPagesBuilder(folder.root());
      FreshIndex index =
          new FreshIndex(
              new IndexFolder(pages.root().resolve(".hodos")),
              new PagedIndex(compiler, new SegmentsFolder(pages.root().resolve(".hodos"))),
              "abc-25");
      int removal = 2;
      for (int edit : edits) {
        String path = paths.get(edit / 3);
        if (edit % 3 == removal) {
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
  void whenOnePagesProseChangesThenTheFolderWrittenPageByPageEqualsOneFullCompile() {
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
    IndexFolder folder = new IndexFolder(root.resolve(".hodos"));
    FreshIndex index =
        new FreshIndex(
            folder, new PagedIndex(compiler, new SegmentsFolder(root.resolve(".hodos"))), "abc-25");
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
}
