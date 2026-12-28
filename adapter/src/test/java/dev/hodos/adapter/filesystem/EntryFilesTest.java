package dev.hodos.adapter.filesystem;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.EntryFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EntryFilesTest {

  @TempDir private Path root;

  @Test
  void aRuleFileInDotFolderIsReadWithItsComments() throws IOException {
    Files.createDirectories(root.resolve(".cursor/rules"));
    Files.writeString(root.resolve(".cursor/rules/style.mdc"), "Rules.\n\n<!-- run it -->\n");

    assertThat(new EntryFiles(root).read(List.of(".cursor/rules/**")))
        .containsExactly(
            new EntryFile(
                ".cursor/rules/style.mdc",
                "Rules.\n\n<!-- run it -->\n",
                List.of(new Comment("run it", new Span(".cursor/rules/style.mdc", 3, 3)))));
  }

  @Test
  void anEntryFileThatIsNotUtf8TextIsSkippedAndTheOthersAreStillRead() throws IOException {
    Files.createDirectories(root.resolve(".cursor/rules"));
    Files.write(
        root.resolve(".cursor/rules/image.mdc"), new byte[] {(byte) 0x89, 'P', (byte) 0xFF});
    Files.writeString(root.resolve(".cursor/rules/style.mdc"), "Rules.\n");

    assertThat(new EntryFiles(root).read(List.of(".cursor/rules/**")))
        .extracting(EntryFile::path)
        .containsExactly(".cursor/rules/style.mdc");
  }

  @Test
  void anIgnoredEntryFileIsNotRead() throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.createDirectories(root.resolve(".claude"));
    Files.writeString(root.resolve(".gitignore"), ".claude/\n");
    Files.writeString(root.resolve(".claude/notes.md"), "Notes.\n");

    assertThat(new EntryFiles(root).read(List.of(".claude/**/*.md"))).isEmpty();
  }

  @Test
  void markdownFileInsideOneDotFolderIsAnEntryFileAndOneOutsideItIsNone() throws IOException {
    Files.createDirectories(root.resolve(".claude/rules"));
    Files.writeString(root.resolve(".claude/rules/style.md"), "Rules.\n");
    Files.writeString(root.resolve("guide.md"), "Guide.\n");

    assertThat(new EntryFiles(root).read(List.of("**/*.md")))
        .extracting(EntryFile::path)
        .containsExactly(".claude/rules/style.md");
  }

  @Test
  void aFileInsideTheGitFolderIsNeverRead() throws IOException {
    Files.createDirectories(root.resolve(".git/info"));
    Files.writeString(root.resolve(".git/info/notes.txt"), "Inside.\n");
    Files.writeString(root.resolve("notes.txt"), "Outside.\n");

    assertThat(new EntryFiles(root).read(List.of("**/*.txt")))
        .extracting(EntryFile::path)
        .containsExactly("notes.txt");
  }

  @Test
  void aGlobMatchingNothingReadsNothing() throws IOException {
    Files.writeString(root.resolve(".cursorrules"), "Rules.\n");

    assertThat(new EntryFiles(root).read(List.of(".kiro/steering/**"))).isEmpty();
  }

  @Test
  void aLinkToPageOfTheTreeIsNotReadTwice() throws IOException {
    Files.createDirectories(root.resolve(".cursor/rules"));
    Files.writeString(root.resolve("rules.md"), "Shared.\n");
    Files.createSymbolicLink(root.resolve(".cursor/rules/shared.md"), root.resolve("rules.md"));
    Files.writeString(root.resolve(".cursor/rules/own.txt"), "Own.\n");

    assertThat(new EntryFiles(root).read(List.of(".cursor/rules/**", "*.md")))
        .extracting(EntryFile::path)
        .containsExactly(".cursor/rules/own.txt");
  }

  @Test
  void whenFileGoesMidWalkThenItIsReadAsAbsent() throws IOException {
    Files.createDirectories(root.resolve(".claude"));
    Files.createSymbolicLink(root.resolve(".claude/gone.md"), root.resolve("missing.md"));
    Files.writeString(root.resolve(".claude/kept.md"), "Kept.\n");

    assertThat(new EntryFiles(root).read(List.of(".claude/**")))
        .extracting(EntryFile::path)
        .containsExactly(".claude/kept.md");
  }

  @Test
  void whenFolderHoldsGitFileThenItsEntryFilesAreNotRead() throws IOException {
    Files.createDirectories(root.resolve(".claude/worktrees/other/.claude"));
    Files.writeString(root.resolve(".claude/worktrees/other/.git"), "gitdir: elsewhere\n");
    Files.writeString(root.resolve(".claude/worktrees/other/.claude/notes.md"), "Other.\n");
    Files.writeString(root.resolve(".claude/notes.md"), "Mine.\n");

    assertThat(new EntryFiles(root).read(List.of(".claude/**")))
        .extracting(EntryFile::path)
        .containsExactly(".claude/notes.md");
  }
}
