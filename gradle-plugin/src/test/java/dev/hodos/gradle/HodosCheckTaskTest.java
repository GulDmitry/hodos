package dev.hodos.gradle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.gradle.api.GradleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HodosCheckTaskTest {

  @TempDir private Path root;

  @Test
  void treeWithOneBrokenLinkFailsTheTaskWithTheFindingInItsMessage() throws IOException {
    Files.writeString(root.resolve("README.md"), "# Notes\n\nSee [the guide](missing.md).\n");
    HodosCheckTask task = new TestProjectBuilder(root).withDistribution().hodosCheck();

    assertThatThrownBy(task::check)
        .isInstanceOf(GradleException.class)
        .hasMessage(
            "hodos check exited 1:\nREADME.md:3: link `missing.md` reaches no file [links]\n");
  }

  @Test
  void cleanTreePassesLeavingAnEmptyReport() throws IOException {
    Files.writeString(root.resolve("README.md"), "# Notes\n\nPlain text.\n");
    HodosCheckTask task = new TestProjectBuilder(root).withDistribution().hodosCheck();

    task.check();

    assertThat(root.resolve("build/reports/hodos/check.txt")).isEmptyFile();
  }

  @Test
  void ignoreFilesGradleExcludesByDefaultAreInputsOfTheTask() throws IOException {
    Files.createDirectories(root.resolve("docs"));
    Files.writeString(root.resolve(".gitignore"), "drafts/\n");
    Files.writeString(root.resolve("docs/.gitattributes"), "*.md text\n");
    HodosCheckTask task = new TestProjectBuilder(root).hodosCheck();

    assertThat(task.getTreeFiles().getFiles())
        .contains(
            root.toRealPath().resolve(".gitignore").toFile(),
            root.toRealPath().resolve("docs/.gitattributes").toFile());
  }

  @Test
  void fileBuildsWriteIsNoInputOfTheTask() throws IOException {
    Files.createDirectories(root.resolve("docs/build"));
    Files.writeString(root.resolve("docs/build/notes.md"), "# Notes\n");
    HodosCheckTask task = new TestProjectBuilder(root).hodosCheck();

    assertThat(task.getTreeFiles().getFiles())
        .doesNotContain(root.toRealPath().resolve("docs/build/notes.md").toFile());
  }

  @Test
  void emptyDistributionFailsNamingTheConfiguration() {
    HodosCheckTask task = new TestProjectBuilder(root).hodosCheck();

    assertThatThrownBy(task::check)
        .isInstanceOf(GradleException.class)
        .hasMessage(
            "the configuration `hodos` holds no distribution: add its jars as a dependency");
  }
}
