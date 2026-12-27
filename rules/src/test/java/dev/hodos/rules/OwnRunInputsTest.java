package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class OwnRunInputsTest {

  private final Path root = Path.of(System.getProperty("hodos.root"));
  private final CodeBase codeBase;

  OwnRunInputsTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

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

    assertThat(build).contains("'.hodos/cache/**'");
  }

  @Test
  void whenTheOwnRunsAreDeclaredThenTheIndexFolderIsNoInputOfTheirs() throws IOException {
    String build = Files.readString(root.resolve("cli/build.gradle"));

    assertThat(build).contains("exclude '.hodos/index/**'").doesNotContain(".hodos/index.json");
  }

  @Test
  void aReleaseRunRunsTheOwnTasksWithoutTheCache() throws IOException {
    String build = Files.readString(root.resolve("cli/build.gradle"));

    assertThat(build)
        .contains("providers.gradleProperty('noCache').present ? ['--no-cache'] : []")
        .contains("task.args([command] + uncached + ['.'])");
  }

  @Test
  void whenRuleInputsPluginIsReadThenItHandsOverEdgesAndWalksNone() throws IOException {
    String plugin =
        Files.readString(root.resolve("build-logic/src/main/groovy/hodos.rule-inputs.gradle"));

    assertThat(plugin).contains("systemProperty 'hodos.edges'").doesNotContain("def walk");
  }

  @Test
  void whenBuildFileOtherThanRulesAppliesRuleInputsPluginThenTheRuleFails() {
    assertThat(codeBase.sourceRoots())
        .map(sourceRoot -> sourceRoot.substring(0, sourceRoot.indexOf('/')))
        .filteredOn(
            module -> codeBase.text(module + "/build.gradle").contains("'hodos.rule-inputs'"))
        .containsOnly("rules");
  }
}
