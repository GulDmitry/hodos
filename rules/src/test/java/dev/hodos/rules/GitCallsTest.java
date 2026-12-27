package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class GitCallsTest {

  private final CodeBase codeBase;
  private final TreeFiles treeFiles = new TreeFiles();

  GitCallsTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

  @Test
  void whenTheHarnessMainSourcesAreReadThenOnlyGitRepoHoldsTheWordGitAsACommand() {
    List<String> sources = treeFiles.under("harness/src/main/java");

    assertThat(sources)
        .isNotEmpty()
        .filteredOn(source -> !source.endsWith("/host/GitRepo.java"))
        .allSatisfy(
            source -> assertThat(codeBase.text(source)).as(source).doesNotContain("\"git\""));
    assertThat(codeBase.text("harness/src/main/java/dev/hodos/harness/host/GitRepo.java"))
        .contains("\"git\"");
  }

  @Test
  void whenTheHarnessMainSourcesAreReadThenNoClassIsNamedGit() {
    assertThat(treeFiles.under("harness/src/main/java"))
        .noneMatch(source -> source.endsWith("/Git.java"));
  }
}
