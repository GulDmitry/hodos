package dev.hodos.adapter.targets;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.Commands.KnownTarget;
import dev.hodos.core.port.BuildTargets.Target;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TextTargetsTest {

  @TempDir Path root;

  @Test
  void aMakeTargetIsARuleOfTheMakefile() throws IOException {
    Files.writeString(
        root.resolve("Makefile"), "CC := cc\n.PHONY: build\nbuild docs: deps\n\tcc -o app\n");

    assertThat(new TextTargets(root, List.of()).named("make build release VERBOSE=1"))
        .containsExactly(new Target("build", true), new Target("release", false));
  }

  @Test
  void aGradleTaskIsOneABuildScriptRegistersOrTheConfigurationKnows() throws IOException {
    Files.writeString(root.resolve("settings.gradle"), "rootProject.name = 'demo'\n");
    Files.createDirectories(root.resolve("build-logic/src/main/groovy"));
    Files.writeString(
        root.resolve("build-logic/src/main/groovy/demo.gradle"), "tasks.register('gate') {\n}\n");
    Files.writeString(root.resolve("build.gradle"), "task docs {\n}\n");

    assertThat(
            new TextTargets(root, List.of(new KnownTarget("gradle", "test", "the java plugin")))
                .named("./gradlew gate docs test publish --tests '*Foo' -x pmdMain"))
        .containsExactly(
            new Target("gate", true),
            new Target("docs", true),
            new Target("test", true),
            new Target("publish", false),
            new Target("pmdMain", false));
  }

  @Test
  void aGradleProjectPathNamesAnIncludedProject() throws IOException {
    Files.writeString(root.resolve("settings.gradle"), "include 'core', 'cli'\n");
    Files.writeString(root.resolve("build.gradle"), "tasks.register('profileTest')\n");

    assertThat(
            new TextTargets(root, List.of())
                .named("cd demo && ./gradlew :cli:profileTest :web:profileTest :cli:help"))
        .containsExactly(
            new Target(":cli:profileTest", true),
            new Target(":web:profileTest", false),
            new Target(":cli:help", true));
  }

  @Test
  void anNpmScriptIsAKeyOfThePackageFilesScripts() throws IOException {
    Files.writeString(root.resolve("package.json"), "{\"scripts\": {\"lint\": \"eslint .\"}}");

    assertThat(new TextTargets(root, List.of()).named("npm run lint; npm run e2e; npm install"))
        .containsExactly(new Target("lint", true), new Target("e2e", false));
  }
}
