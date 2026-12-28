package dev.hodos.gradle;

import java.io.File;
import java.nio.file.Path;
import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;

final class TestProjectBuilder {

  private final Project project;

  TestProjectBuilder(Path root) {
    project = ProjectBuilder.builder().withProjectDir(root.toFile()).build();
    project.getPluginManager().apply("dev.hodos");
  }

  TestProjectBuilder withDistribution() {
    project
        .getDependencies()
        .add(
            "hodos",
            project.files(
                (Object[]) System.getProperty("hodos.distribution").split(File.pathSeparator)));
    return this;
  }

  HodosCheckTask hodosCheck() {
    return (HodosCheckTask) project.getTasks().getByName("hodosCheck");
  }
}
