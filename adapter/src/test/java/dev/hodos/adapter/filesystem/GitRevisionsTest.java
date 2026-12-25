package dev.hodos.adapter.filesystem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.ZoneOffset;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.lib.PersonIdent;
import org.eclipse.jgit.revwalk.RevCommit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GitRevisionsTest {

  @TempDir private Path root;

  @Test
  void aRevisionsFilesAreWrittenAsItsCommitHeldThem() throws Exception {
    Files.createDirectories(root.resolve("tree/specs"));
    Files.writeString(root.resolve("tree/specs/a.md"), "first\n");
    Files.writeString(root.resolve("outside.md"), "outside\n");
    PersonIdent author =
        new PersonIdent(
            "A", "a@example.org", Instant.parse("2026-01-10T00:00:00Z"), ZoneOffset.UTC);
    RevCommit first;
    try (Git git = Git.init().setDirectory(root.toFile()).call()) {
      git.add().addFilepattern(".").call();
      first =
          git.commit().setMessage("a").setAuthor(author).setCommitter(author).setSign(false).call();
    }
    Files.writeString(root.resolve("tree/specs/a.md"), "edited\n");

    Path written = new GitRevisions(root.resolve("tree")).tree(first.getName());

    assertThat(written).isEqualTo(root.resolve("tree/.hodos/revisions/" + first.getName()));
    assertThat(written.resolve("specs/a.md")).hasContent("first");
    assertThat(written.resolve("outside.md")).doesNotExist();
  }

  @Test
  void aRevisionAlreadyWrittenIsNotWrittenAgain() throws Exception {
    Files.writeString(root.resolve("a.md"), "first\n");
    PersonIdent author =
        new PersonIdent(
            "A", "a@example.org", Instant.parse("2026-01-10T00:00:00Z"), ZoneOffset.UTC);
    try (Git git = Git.init().setDirectory(root.toFile()).call()) {
      git.add().addFilepattern("a.md").call();
      git.commit().setMessage("a").setAuthor(author).setCommitter(author).setSign(false).call();
    }
    GitRevisions revisions = new GitRevisions(root);
    Path written = revisions.tree("HEAD");
    FileTime stamp = FileTime.from(Instant.parse("2026-01-11T00:00:00Z"));
    Files.setLastModifiedTime(written.resolve("a.md"), stamp);

    revisions.tree("HEAD");

    assertThat(Files.getLastModifiedTime(written.resolve("a.md"))).isEqualTo(stamp);
  }

  @Test
  void aRevisionNoCommitCarriesIsRefusedNamingIt() throws Exception {
    Git.init().setDirectory(root.toFile()).call().close();

    assertThatThrownBy(() -> new GitRevisions(root).tree("nowhere"))
        .isInstanceOf(RevisionException.class)
        .hasMessage("no commit carries the revision `nowhere`");
  }

  @Test
  void aFolderInNoRepositoryIsRefused() {
    assertThatThrownBy(() -> new GitRevisions(root).tree("HEAD"))
        .isInstanceOf(RevisionException.class)
        .hasMessageEndingWith("is in no git repository, so it has no revision");
  }

  @Test
  void touchedNamesCommittedStagedUnstagedAndUntrackedPathsButNoIgnoredOne() throws Exception {
    Files.createDirectories(root.resolve("tree"));
    for (String name : new String[] {"committed", "staged", "unstaged", "kept"}) {
      Files.writeString(root.resolve("tree/" + name + ".md"), "first\n");
    }
    Files.writeString(root.resolve("tree/.gitignore"), "*.log\n");
    PersonIdent author =
        new PersonIdent(
            "A", "a@example.org", Instant.parse("2026-01-10T00:00:00Z"), ZoneOffset.UTC);
    try (Git git = Git.init().setDirectory(root.toFile()).call()) {
      git.add().addFilepattern(".").call();
      git.commit().setMessage("a").setAuthor(author).setCommitter(author).setSign(false).call();
      Files.writeString(root.resolve("tree/committed.md"), "second\n");
      git.add().addFilepattern(".").call();
      git.commit().setMessage("b").setAuthor(author).setCommitter(author).setSign(false).call();
      Files.writeString(root.resolve("tree/staged.md"), "second\n");
      git.add().addFilepattern("tree/staged.md").call();
    }
    Files.writeString(root.resolve("tree/unstaged.md"), "second\n");
    Files.writeString(root.resolve("tree/untracked.md"), "new\n");
    Files.writeString(root.resolve("tree/run.log"), "ignored\n");

    assertThat(new GitRevisions(root.resolve("tree")).touched("HEAD~1"))
        .containsExactly("committed.md", "staged.md", "unstaged.md", "untracked.md");
  }
}
