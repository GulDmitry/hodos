package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class OwnRunInputsTest {

  private final Path root = Path.of(System.getProperty("hodos.root"));

  @Test
  void aChangedGitignoreOrGitattributesOfAnyFolderRunsTheCachedOwnTasksAgain() throws IOException {
    String build = Files.readString(root.resolve("cli/build.gradle"));
    String settings = Files.readString(root.resolve("settings.gradle"));

    assertThat(build).contains("include '**/.gitignore', '**/.gitattributes'");
    assertThat(settings)
        .contains("removeDefaultExclude('**/.gitignore')")
        .contains("removeDefaultExclude('**/.gitattributes')");
  }

  @Test
  void aChangedKeyVariableValueRunsTheCachedOwnTasksAgain() throws IOException {
    String build = Files.readString(root.resolve("cli/build.gradle"));

    assertThat(build).contains("key-variable").contains("providers.environmentVariable(name)");
  }

  @Test
  void aChangedPathRunsTheCachedOwnTasksAgain() throws IOException {
    String build = Files.readString(root.resolve("cli/build.gradle"));

    assertThat(build).contains("providers.environmentVariable('PATH')");
  }

  @Test
  void theCacheFolderIsNoInputOfTheCachedOwnTasks() throws IOException {
    String build = Files.readString(root.resolve("cli/build.gradle"));

    assertThat(build).contains("exclude '.hodos/index.json', '.hodos/cache/**'");
  }

  @Test
  void aReleaseRunRunsTheOwnTasksWithoutTheCache() throws IOException {
    String build = Files.readString(root.resolve("cli/build.gradle"));

    assertThat(build)
        .contains("providers.gradleProperty('noCache').present ? ['--no-cache'] : []")
        .contains("task.args([command] + uncached + ['.'])");
  }
}
