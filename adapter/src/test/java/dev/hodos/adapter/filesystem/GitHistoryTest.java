package dev.hodos.adapter.filesystem;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.Introduced;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.MergeCommand;
import org.eclipse.jgit.lib.PersonIdent;
import org.eclipse.jgit.revwalk.RevCommit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GitHistoryTest {

  @TempDir private Path root;

  @Test
  void pathFirstCommittedSecondNamesThatCommitAndTheOneBeforeIt() throws Exception {
    Files.createDirectories(root.resolve("tree"));
    Files.writeString(root.resolve("tree/a.md"), "a\n");
    Files.writeString(root.resolve("tree/b.md"), "b\n");
    RevCommit first;
    RevCommit second;
    PersonIdent author =
        new PersonIdent(
            "A", "a@example.org", Instant.parse("2026-01-10T00:00:00Z"), ZoneOffset.UTC);
    try (Git git = Git.init().setDirectory(root.toFile()).call()) {
      git.add().addFilepattern("tree/a.md").call();
      first =
          git.commit().setMessage("a").setAuthor(author).setCommitter(author).setSign(false).call();
      git.add().addFilepattern("tree/b.md").call();
      second =
          git.commit().setMessage("b").setAuthor(author).setCommitter(author).setSign(false).call();
    }

    GitHistory history = new GitHistory(root.resolve("tree"));

    assertThat(history.first("b.md"))
        .contains(new Introduced(second.getName(), Optional.of(first.getName())));
    assertThat(history.first("a.md")).contains(new Introduced(first.getName(), Optional.empty()));
  }

  @Test
  void pathCommittedBeforeSideBranchWhoseClockRanBehindIsTracedToTheCommitAddingIt()
      throws Exception {
    Files.createDirectories(root.resolve("tree"));
    Files.writeString(root.resolve("tree/a.md"), "a\n");
    RevCommit added;
    try (Git git = Git.init().setDirectory(root.toFile()).setInitialBranch("main").call()) {
      git.add().addFilepattern("tree/a.md").call();
      PersonIdent late =
          new PersonIdent(
              "A", "a@example.org", Instant.parse("2026-01-25T00:00:00Z"), ZoneOffset.UTC);
      added = git.commit().setMessage("a").setAuthor(late).setCommitter(late).setSign(false).call();
      Files.writeString(root.resolve("tree/x.md"), "x\n");
      git.add().addFilepattern("tree/x.md").call();
      PersonIdent early =
          new PersonIdent(
              "A", "a@example.org", Instant.parse("2026-01-10T00:00:00Z"), ZoneOffset.UTC);
      git.commit().setMessage("x").setAuthor(early).setCommitter(early).setSign(false).call();
      git.checkout().setCreateBranch(true).setName("side").setStartPoint(added).call();
      Files.writeString(root.resolve("tree/c.md"), "c\n");
      git.add().addFilepattern("tree/c.md").call();
      PersonIdent between =
          new PersonIdent(
              "A", "a@example.org", Instant.parse("2026-01-20T00:00:00Z"), ZoneOffset.UTC);
      git.commit().setMessage("c").setAuthor(between).setCommitter(between).setSign(false).call();
      Files.writeString(root.resolve("tree/b.md"), "b\n");
      git.add().addFilepattern("tree/b.md").call();
      PersonIdent earliest =
          new PersonIdent(
              "A", "a@example.org", Instant.parse("2026-01-05T00:00:00Z"), ZoneOffset.UTC);
      RevCommit side =
          git.commit()
              .setMessage("b")
              .setAuthor(earliest)
              .setCommitter(earliest)
              .setSign(false)
              .call();
      git.checkout().setName("main").call();
      git.merge()
          .include(side)
          .setCommit(false)
          .setFastForward(MergeCommand.FastForwardMode.NO_FF)
          .call();
      PersonIdent last =
          new PersonIdent(
              "A", "a@example.org", Instant.parse("2026-01-30T00:00:00Z"), ZoneOffset.UTC);
      git.commit().setMessage("m").setAuthor(last).setCommitter(last).setSign(false).call();
    }

    assertThat(new GitHistory(root.resolve("tree")).first("a.md"))
        .contains(new Introduced(added.getName(), Optional.empty()));
  }

  @Test
  void treeOutsideAnyRepositoryNamesNoCommit() {
    assertThat(new GitHistory(root).first("a.md")).isEmpty();
  }
}
