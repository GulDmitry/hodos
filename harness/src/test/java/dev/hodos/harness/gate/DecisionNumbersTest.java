package dev.hodos.harness.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.host.TestGitRepoBuilder;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.StringWriter;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DecisionNumbersTest {

  @TempDir private Path repository;

  @Test
  void
      whenTheFolderHolds0001To0028AndOneRecordWaitsThenItBecomes0029AndEveryLinkAndTheIndexRowFollow()
          throws Exception {
    TestGitRepoBuilder git = new TestGitRepoBuilder(repository);
    for (int number = 1; number <= 28; number++) {
      git.track("docs/decisions/%04d-d%d.md".formatted(number, number), "d\n", "d" + number);
    }
    git.track("docs/decisions/NNNN-x.md", "# NNNN — x\n", "record")
        .track("docs/decisions/README.md", "- [NNNN — X](NNNN-x.md)\n", "index")
        .track("docs/other.md", "see [x](decisions/NNNN-x.md)\nNNNN stays\n", "link");

    Context context = new TestContextBuilder(repository).hostPrograms().build(new StringWriter());

    new DecisionNumbers(context, new Git(context)).apply();

    assertThat(repository.resolve("docs/decisions/0029-x.md")).exists();
    assertThat(repository.resolve("docs/decisions/NNNN-x.md")).doesNotExist();
    assertThat(repository.resolve("docs/decisions/README.md"))
        .hasContent("- [0029 — X](0029-x.md)\n");
    assertThat(repository.resolve("docs/other.md"))
        .hasContent("see [x](decisions/0029-x.md)\nNNNN stays\n");
  }

  @Test
  void whenTwoRecordsWaitThenTheyGet0029And0030InNameOrder() throws Exception {
    TestGitRepoBuilder git = new TestGitRepoBuilder(repository);
    git.track("docs/decisions/0028-old.md", "d\n", "old")
        .track("docs/decisions/NNNN-a.md", "a\n", "a")
        .track("docs/decisions/NNNN-b.md", "b\n", "b");

    Context context = new TestContextBuilder(repository).hostPrograms().build(new StringWriter());

    new DecisionNumbers(context, new Git(context)).apply();

    assertThat(repository.resolve("docs/decisions").toFile().list())
        .contains("0029-a.md", "0030-b.md");
  }

  @Test
  void whenALineLinksTwoPendingRecordsThenEachLinkGetsItsOwnNumber() throws Exception {
    TestGitRepoBuilder git = new TestGitRepoBuilder(repository);
    git.track("docs/decisions/0028-old.md", "d\n", "old")
        .track("docs/decisions/NNNN-a.md", "a\n", "a")
        .track("docs/decisions/NNNN-b.md", "b\n", "b")
        .track("docs/other.md", "[a](decisions/NNNN-a.md) and [b](decisions/NNNN-b.md)\n", "link");

    Context context = new TestContextBuilder(repository).hostPrograms().build(new StringWriter());

    new DecisionNumbers(context, new Git(context)).apply();

    assertThat(repository.resolve("docs/other.md"))
        .hasContent("[a](decisions/0029-a.md) and [b](decisions/0030-b.md)\n");
  }
}
