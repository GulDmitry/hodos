package dev.hodos.gradle;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import javax.inject.Inject;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.CacheableTask;
import org.gradle.api.tasks.Classpath;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.LocalState;
import org.gradle.api.tasks.Nested;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;
import org.gradle.jvm.toolchain.JavaLauncher;
import org.gradle.process.ExecOperations;

@CacheableTask
public abstract class HodosCheckTask extends DefaultTask {

  private final ExecOperations exec;

  // Gradle implements the abstract getters in a subclass it generates and injects through this.
  @SuppressWarnings("InjectOnConstructorOfAbstractClass")
  @Inject
  public HodosCheckTask(ExecOperations exec) {
    super();
    this.exec = exec;
  }

  @Classpath
  public abstract ConfigurableFileCollection getDistribution();

  @Nested
  public abstract Property<JavaLauncher> getLauncher();

  // The tree's files decide; where it lies does not.
  @Internal
  public abstract DirectoryProperty getTree();

  @InputFiles
  @PathSensitive(PathSensitivity.RELATIVE)
  public abstract ConfigurableFileCollection getTreeFiles();

  // hodos's cache between runs: no input, dropped when the report comes from the build cache.
  @LocalState
  public abstract DirectoryProperty getCache();

  @OutputFile
  public abstract RegularFileProperty getReport();

  @TaskAction
  public void check() {
    if (getDistribution().isEmpty()) {
      throw new GradleException(
          "the configuration `hodos` holds no distribution: add its jars as a dependency");
    }
    File report = getReport().get().getAsFile();
    int exit = run(report, getTree().get().getAsFile().getAbsolutePath());
    if (exit != 0) {
      throw new GradleException("hodos check exited " + exit + ":\n" + text(report));
    }
  }

  private int run(File report, String tree) {
    try {
      Files.createDirectories(report.toPath().getParent());
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot create the folder of " + report, e);
    }
    try (OutputStream out = Files.newOutputStream(report.toPath())) {
      return exec.javaexec(
              java -> {
                java.executable(getLauncher().get().getExecutablePath().getAsFile());
                java.classpath(getDistribution());
                java.getMainClass().set("dev.hodos.cli.Hodos");
                java.args("check", tree);
                java.setStandardOutput(out);
                java.setIgnoreExitValue(true);
              })
          .getExitValue();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + report, e);
    }
  }

  private static String text(File report) {
    try {
      return Files.readString(report.toPath());
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + report, e);
    }
  }
}
