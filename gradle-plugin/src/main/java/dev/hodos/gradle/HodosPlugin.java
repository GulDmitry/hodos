package dev.hodos.gradle;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.gradle.api.NamedDomainObjectProvider;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.artifacts.DependencyScopeConfiguration;
import org.gradle.api.artifacts.ResolvableConfiguration;
import org.gradle.api.file.Directory;
import org.gradle.api.tasks.TaskProvider;
import org.gradle.api.tasks.util.PatternFilterable;
import org.gradle.jvm.toolchain.JavaLanguageVersion;
import org.gradle.jvm.toolchain.JavaToolchainService;
import org.gradle.language.base.plugins.LifecycleBasePlugin;

public final class HodosPlugin implements Plugin<Project> {

  // The Java version the distribution is compiled for.
  private static final int JAVA = 25;
  private static final String HODOS = ".hodos";

  @Override
  public void apply(Project project) {
    project.getPluginManager().apply(LifecycleBasePlugin.class);
    project.getPluginManager().apply("jvm-toolchains");
    NamedDomainObjectProvider<DependencyScopeConfiguration> declared =
        project.getConfigurations().dependencyScope("hodos");
    NamedDomainObjectProvider<ResolvableConfiguration> distribution =
        project
            .getConfigurations()
            .resolvable("hodosDistribution", resolvable -> resolvable.extendsFrom(declared.get()));
    TaskProvider<HodosCheckTask> check =
        project
            .getTasks()
            .register(
                "hodosCheck", HodosCheckTask.class, task -> configure(task, project, distribution));
    project
        .getTasks()
        .named(LifecycleBasePlugin.CHECK_TASK_NAME)
        .configure(task -> task.dependsOn(check));
  }

  private static void configure(
      HodosCheckTask task,
      Project project,
      NamedDomainObjectProvider<ResolvableConfiguration> distribution) {
    task.setGroup(LifecycleBasePlugin.VERIFICATION_GROUP);
    task.setDescription("Runs hodos check over the project's tree.");
    task.getDistribution().from(distribution);
    task.getLauncher()
        .set(
            project
                .getExtensions()
                .getByType(JavaToolchainService.class)
                .launcherFor(java -> java.getLanguageVersion().set(JavaLanguageVersion.of(JAVA))));
    Directory tree = project.getLayout().getProjectDirectory();
    task.getTree().set(tree);
    task.getTreeFiles().from(project.fileTree(tree, HodosPlugin::treeFiles));
    task.getTreeFiles().from(project.provider(() -> ignoreFiles(tree.getAsFile().toPath())));
    task.getCache().set(tree.dir(HODOS + "/cache"));
    task.getReport().set(project.getLayout().getBuildDirectory().file("reports/hodos/check.txt"));
  }

  // Any file a link names decides, so every file is an input but what builds and hodos write.
  private static void treeFiles(PatternFilterable files) {
    files.exclude("**/build/**", "**/.gradle/**", HODOS, HODOS + "/**");
  }

  // Gradle's default excludes drop these from every file tree, though the gates read them.
  private static List<File> ignoreFiles(Path tree) {
    try (Stream<Path> found =
        Files.find(
            tree,
            Integer.MAX_VALUE,
            (path, _) ->
                !path.startsWith(tree.resolve(HODOS))
                    && Set.of(".gitignore", ".gitattributes")
                        .contains(path.getFileName().toString()))) {
      return found.map(Path::toFile).toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot walk " + tree, e);
    }
  }
}
