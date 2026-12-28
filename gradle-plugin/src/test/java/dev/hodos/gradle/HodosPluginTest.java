package dev.hodos.gradle;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.gradle.api.Project;
import org.gradle.api.Task;
import org.gradle.testfixtures.ProjectBuilder;
import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.gradle.testkit.runner.TaskOutcome;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HodosPluginTest {

  @TempDir private Path root;

  @Test
  void buildApplyingThePluginWithOneFindingFailsCheckPrintingIt() throws IOException {
    GradleRunner runner = new TestBuildBuilder(root).running("check");
    Files.writeString(root.resolve("README.md"), "# Notes\n\nSee [the guide](missing.md).\n");

    BuildResult result = runner.buildAndFail();

    assertThat(result.task(":hodosCheck")).extracting("outcome").isEqualTo(TaskOutcome.FAILED);
    assertThat(result.getOutput())
        .contains("README.md:3: link `missing.md` reaches no file [links]");
  }

  @Test
  void unchangedTreeLeavesTheTaskUpToDateOnTheSecondRun() throws IOException {
    GradleRunner runner = new TestBuildBuilder(root).running("hodosCheck");
    Files.writeString(root.resolve("README.md"), "# Notes\n\nPlain text.\n");

    runner.build();
    BuildResult second = runner.build();

    assertThat(second.task(":hodosCheck")).extracting("outcome").isEqualTo(TaskOutcome.UP_TO_DATE);
  }

  @Test
  void deletedImageOneLinkNamesRerunsTheTaskAndFailsIt() throws IOException {
    GradleRunner runner = new TestBuildBuilder(root).running("hodosCheck");
    Files.writeString(root.resolve("README.md"), "# Notes\n\nSee [the diagram](diagram.png).\n");
    Files.write(root.resolve("diagram.png"), new byte[] {1});
    runner.build();
    Files.delete(root.resolve("diagram.png"));

    BuildResult second = runner.buildAndFail();

    assertThat(second.getOutput())
        .contains("README.md:3: link `diagram.png` reaches no file [links]");
  }

  @Test
  void changedGitignoreRerunsTheTask() throws IOException {
    GradleRunner runner = new TestBuildBuilder(root).running("hodosCheck");
    Files.writeString(root.resolve("README.md"), "# Notes\n\nPlain text.\n");
    Files.writeString(root.resolve(".gitignore"), "drafts/\n");
    runner.build();
    Files.writeString(root.resolve(".gitignore"), "notes/\n");

    BuildResult second = runner.build();

    assertThat(second.task(":hodosCheck")).extracting("outcome").isEqualTo(TaskOutcome.SUCCESS);
  }

  @Test
  void appliedPluginAddsHodosCheckAsVerificationTaskThatCheckDependsOn() {
    Project project = ProjectBuilder.builder().withProjectDir(root.toFile()).build();

    project.getPluginManager().apply("dev.hodos");

    Task hodosCheck = project.getTasks().getByName("hodosCheck");
    assertThat(hodosCheck.getGroup()).isEqualTo("verification");
    assertThat(hodosCheck.getDescription()).isEqualTo("Runs hodos check over the project's tree.");
    Task check = project.getTasks().getByName("check");
    assertThat(check.getTaskDependencies().getDependencies(check))
        .map(Task::getName)
        .contains("hodosCheck");
  }
}
