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
}
