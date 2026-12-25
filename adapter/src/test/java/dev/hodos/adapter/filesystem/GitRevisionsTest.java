package dev.hodos.adapter.filesystem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import org.eclipse.jgit.api.Git;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GitRevisionsTest {

  @TempDir private Path root;

  @Test
  void aRevisionsFilesAreWrittenAsItsCommitHeldThem() throws Exception {
    Files.createDirectories(root.resolve("tree/specs"));
    Files.writeString(root.resolve("tree/specs/a.md"), "first\n");
    Files.writeString(root.resolve("outside.md"), "outside\n");
    String first = new TestGitRepositoryBuilder(root).commitAll("a");
    Files.writeString(root.resolve("tree/specs/a.md"), "edited\n");

    Path written = new GitRevisions(root.resolve("tree")).tree(first);

    assertThat(written).isEqualTo(root.resolve("tree/.hodos/revisions/" + first));
    assertThat(written.resolve("specs/a.md")).hasContent("first");
    assertThat(written.resolve("outside.md")).doesNotExist();
  }

  @Test
  void aRevisionAlreadyWrittenIsNotWrittenAgain() throws Exception {
    Files.writeString(root.resolve("a.md"), "first\n");
    new TestGitRepositoryBuilder(root).commitAll("a");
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
    TestGitRepositoryBuilder repository = new TestGitRepositoryBuilder(root);
    repository.commitAll("a");
    Files.writeString(root.resolve("tree/committed.md"), "second\n");
    repository.commitAll("b");
    Files.writeString(root.resolve("tree/staged.md"), "second\n");
    repository.stage("tree/staged.md");
    Files.writeString(root.resolve("tree/unstaged.md"), "second\n");
    Files.writeString(root.resolve("tree/untracked.md"), "new\n");
    Files.writeString(root.resolve("tree/run.log"), "ignored\n");

    assertThat(new GitRevisions(root.resolve("tree")).touched("HEAD~1"))
        .containsExactly("committed.md", "staged.md", "unstaged.md", "untracked.md");
  }
}
