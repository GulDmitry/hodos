package dev.hodos.gradle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.gradle.testkit.runner.GradleRunner;

final class TestBuildBuilder {

  private final Path root;

  TestBuildBuilder(Path root) throws IOException {
    this.root = root;
    Files.writeString(root.resolve("settings.gradle"), "rootProject.name = 'notes'\n");
    Files.writeString(
        root.resolve("build.gradle"),
        "plugins { id 'dev.hodos' }\n"
            + "dependencies { hodos files(providers.gradleProperty('d').get()"
            + ".split(File.pathSeparator)) }\n");
  }

  GradleRunner running(String task) {
    return GradleRunner.create()
        .withProjectDir(root.toFile())
        .withPluginClasspath()
        .withArguments(task, "--no-watch-fs", "-Pd=" + System.getProperty("hodos.distribution"));
  }
}
